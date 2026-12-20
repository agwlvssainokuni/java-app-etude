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

import java.time.Clock;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.jdbc.autoconfigure.JdbcClientAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * 業務日付の保存先の自動構成。DB（{@link JdbcClient}）があれば {@link JdbcBusinessDateStore} の Bean を作る。
 */
@AutoConfiguration(after = JdbcClientAutoConfiguration.class)
@ConditionalOnBean(JdbcClient.class)
public class BusinessDateAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public BusinessDateAutoConfiguration() {
    }

    /**
     * 業務日付の保存先。更新者の既定値は、アプリ名（{@code spring.application.name}）。
     *
     * @param jdbc        DB の窓口
     * @param clock       時計（なければシステムの時計）
     * @param environment 設定
     * @return 業務日付の保存先
     */
    @Bean
    @ConditionalOnMissingBean
    public JdbcBusinessDateStore businessDateStore(JdbcClient jdbc,
            ObjectProvider<Clock> clock, Environment environment) {
        return new JdbcBusinessDateStore(jdbc, clock.getIfAvailable(Clock::systemUTC),
                environment.getProperty("spring.application.name", "unknown"));
    }
}
