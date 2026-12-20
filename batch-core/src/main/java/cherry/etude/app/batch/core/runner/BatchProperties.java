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

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * バッチの仕組みの設定（{@code app.batch.*}）。
 *
 * @param shutdown 中断の扱い
 */
@ConfigurationProperties("app.batch")
public record BatchProperties(@DefaultValue ShutdownProperties shutdown) {

    /**
     * 中断の扱い。
     *
     * @param gracePeriod 中断を受け取ってから、サブコマンドが終わるのを待つ上限
     */
    public record ShutdownProperties(@DefaultValue("10s") Duration gracePeriod) {
    }
}
