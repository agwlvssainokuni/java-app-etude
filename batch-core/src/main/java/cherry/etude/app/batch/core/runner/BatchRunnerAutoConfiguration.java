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

package cherry.etude.app.batch.core.runner;

import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * バッチの仕組みの自動構成。サブコマンドを実行する {@link BatchRunner} を登録する。
 */
@AutoConfiguration
@EnableConfigurationProperties(BatchProperties.class)
public class BatchRunnerAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public BatchRunnerAutoConfiguration() {
    }

    @Bean
    BatchCommandRegistry batchCommandRegistry(ListableBeanFactory beanFactory) {
        return new BatchCommandRegistry(beanFactory);
    }

    @Bean
    BatchRunner batchRunner(BatchCommandRegistry registry, BatchProperties properties) {
        return new BatchRunner(registry, properties.shutdown().gracePeriod());
    }
}
