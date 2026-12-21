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

import java.time.LocalDate;

/**
 * 業務日付の更新の指示。単項目チェック（必須・形式）と、省略時の標準カレンダーの補いは、呼び出し元（入口）が済ませてから作る。
 *
 * @param calendarId カレンダーの ID
 * @param date       新しい業務日付
 * @param updatedBy  更新者
 */
public record UpdateBusinessDateCommand(String calendarId, LocalDate date, String updatedBy) {
}
