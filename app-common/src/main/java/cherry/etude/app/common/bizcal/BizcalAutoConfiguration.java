/*
 * Copyright 2026 agwlvssainokuni
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cherry.etude.app.common.bizcal;

import cherry.bizcal.engine.DefaultBizcal;
import cherry.bizcal.spi.BusinessDateStore;
import cherry.bizcal.spi.CalendarSource;
import cherry.bizcal.yaml.YamlCalendarSource;
import cherry.etude.app.common.businessdate.BusinessDateAutoConfiguration;
import cherry.etude.app.common.businessdate.BusinessDateService;
import cherry.etude.app.common.businessdate.MyBatisBusinessDateStore;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * 業務カレンダーの自動構成。{@link cherry.bizcal.Bizcal}（{@link DefaultBizcal}）と {@link CalendarCatalog} の Bean を作る。
 *
 * <p>定義は {@code app.bizcal.definition-dir} の YAML から読む。managed 方式のカレンダーの業務日付は、
 * {@link BusinessDateStore} の Bean（{@link BusinessDateAutoConfiguration} が作る DB の保存先）から読む。
 */
@AutoConfiguration(after = BusinessDateAutoConfiguration.class)
@EnableConfigurationProperties(BizcalProperties.class)
public class BizcalAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public BizcalAutoConfiguration() {
    }

    /**
     * 業務日付・業務日時・実日付の計算に使う時計。
     *
     * <p>{@code app.clock.fixed}（ISO-8601 の日時。例 {@code 2026-12-21T09:00:00+09:00}）を指定すると、その時刻で止まった時計にする。
     * 試験と動作確認のための設定で、本番では指定しない。
     *
     * @param environment 設定
     * @return 時計（UTC。業務日付は各カレンダーのタイムゾーンで求める）
     */
    @Bean
    @ConditionalOnMissingBean
    public Clock clock(Environment environment) {
        String fixed = environment.getProperty("app.clock.fixed");
        if (fixed == null || fixed.isBlank()) {
            return Clock.systemUTC();
        }
        return Clock.fixed(OffsetDateTime.parse(fixed).toInstant(), ZoneOffset.UTC);
    }

    /**
     * カレンダー定義の供給元。
     *
     * @param properties 業務カレンダーの設定
     * @return YAML の供給元
     * @throws IllegalStateException {@code app.bizcal.definition-dir} が指定されていない場合
     */
    @Bean
    @ConditionalOnMissingBean
    public CalendarSource calendarSource(BizcalProperties properties) {
        Path dir = properties.definitionDir();
        if (dir == null) {
            throw new IllegalStateException(
                    "業務カレンダーの定義の場所が設定されていません。app.bizcal.definition-dir を指定してください");
        }
        return new YamlCalendarSource(dir);
    }

    /**
     * 業務カレンダーの窓口。定義にエラーがあれば起動に失敗する。
     *
     * @param source     定義の供給元
     * @param properties 業務カレンダーの設定
     * @param clock      時計
     * @param store      業務日付の保存先（managed 方式のカレンダーで使う。なくてもよい）
     * @return 業務カレンダーの窓口
     */
    @Bean(destroyMethod = "close")
    @ConditionalOnMissingBean
    public DefaultBizcal bizcal(CalendarSource source, BizcalProperties properties, Clock clock,
            ObjectProvider<BusinessDateStore> store) {
        DefaultBizcal.Builder builder = DefaultBizcal.builder()
                .source(source)
                .defaultCalendar(defaultCalendar(properties))
                .clock(clock);
        store.ifAvailable(builder::businessDateStore);
        Duration interval = properties.reloadInterval();
        if (interval != null) {
            builder.reloadInterval(interval);
        }
        return builder.build();
    }

    /**
     * カレンダー定義そのものへの問い合わせ。
     *
     * @param source     定義の供給元
     * @param properties 業務カレンダーの設定
     * @return カタログ
     */
    @Bean
    @ConditionalOnMissingBean
    public CalendarCatalog calendarCatalog(CalendarSource source, BizcalProperties properties) {
        return new CalendarCatalog(source, defaultCalendar(properties));
    }

    /**
     * 業務日付の更新（画面・API で共有する）。業務日付の保存先（DB）があるときだけ作る。
     *
     * @param catalog カレンダー定義
     * @param store   業務日付の保存先
     * @return サービス
     */
    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnBean(MyBatisBusinessDateStore.class)
    public BusinessDateService businessDateService(CalendarCatalog catalog, MyBatisBusinessDateStore store) {
        return new BusinessDateService(catalog, store);
    }

    private static String defaultCalendar(BizcalProperties properties) {
        String name = properties.defaultCalendar();
        if (name == null || name.isBlank()) {
            throw new IllegalStateException(
                    "標準カレンダーが設定されていません。app.bizcal.default-calendar を指定してください");
        }
        return name;
    }
}
