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

package cherry.etude.app.common.businessdate;

import cherry.bizcal.Bizcal;
import cherry.etude.app.common.bizcal.BizcalAutoConfiguration;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import java.time.Clock;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.mybatis.spring.boot.autoconfigure.MybatisAutoConfiguration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;

/**
 * 業務日付の保存先と更新の自動構成。MyBatis（{@link SqlSessionTemplate}）があれば {@link MyBatisBusinessDateStore} と
 * {@link BusinessDateService} の Bean を作る。保存先は {@link cherry.bizcal.spi.BusinessDateStore} として業務カレンダーからも使われる。
 *
 * <p>{@link BusinessDateMapper} は {@code @MapperScan} で探さず、MyBatis の設定に直接加える。{@code @MapperScan} を置くと、
 * 各アプリのパッケージの {@code @Mapper} を Spring Boot が自動で探さなくなるため。
 */
@AutoConfiguration(after = {MybatisAutoConfiguration.class, BizcalAutoConfiguration.class})
@ConditionalOnBean(SqlSessionTemplate.class)
public class BusinessDateAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public BusinessDateAutoConfiguration() {
    }

    /**
     * MyBatis の設定に {@link BusinessDateMapper} を加える（同じパッケージの XML も読み込まれる）。
     *
     * @return MyBatis の設定を変える処理
     */
    @Bean
    public ConfigurationCustomizer businessDateMapperCustomizer() {
        return configuration -> configuration.addMapper(BusinessDateMapper.class);
    }

    /**
     * 業務日付の保存先。更新者の既定値は、アプリ名（{@code spring.application.name}）。
     *
     * @param sqlSession  MyBatis の窓口（Spring のトランザクションに乗る）
     * @param clock       時計（なければシステムの時計）
     * @param environment 設定
     * @return 業務日付の保存先
     */
    @Bean
    @ConditionalOnMissingBean
    public MyBatisBusinessDateStore businessDateStore(SqlSessionTemplate sqlSession,
            ObjectProvider<Clock> clock, Environment environment) {
        return new MyBatisBusinessDateStore(sqlSession.getMapper(BusinessDateMapper.class),
                clock.getIfAvailable(Clock::systemUTC),
                environment.getProperty("spring.application.name", "unknown"));
    }

    /**
     * 業務日付の参照と更新（画面・API で共有する）。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     * @param store   業務日付の保存先
     * @return サービス
     */
    @Bean
    @ConditionalOnMissingBean
    public BusinessDateService businessDateService(Bizcal bizcal, CalendarCatalog catalog,
            MyBatisBusinessDateStore store) {
        return new BusinessDateService(bizcal, catalog, store);
    }
}
