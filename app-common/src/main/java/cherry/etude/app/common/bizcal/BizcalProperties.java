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

import java.nio.file.Path;
import java.time.Duration;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 業務カレンダーの設定（{@code app.bizcal.*}）。
 *
 * @param definitionDir   カレンダー定義のディレクトリ（{@code calendars/} と {@code holiday-sets/} を持つ。必須）
 * @param defaultCalendar 標準カレンダーの ID（必須）
 * @param reloadInterval  定義の変更を確かめる間隔。省略すると確かめない
 */
@ConfigurationProperties("app.bizcal")
public record BizcalProperties(
        @Nullable Path definitionDir,
        @Nullable String defaultCalendar,
        @Nullable Duration reloadInterval) {
}
