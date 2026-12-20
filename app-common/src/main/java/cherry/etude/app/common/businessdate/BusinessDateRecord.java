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
import java.time.OffsetDateTime;

/**
 * 保存している業務日付（表 {@code business_date} の 1 行）。
 *
 * @param calendarId   カレンダーの ID
 * @param businessDate 業務日付
 * @param updatedAt    更新日時
 * @param updatedBy    更新者（アプリ名やバッチ名）
 */
public record BusinessDateRecord(String calendarId, LocalDate businessDate, OffsetDateTime updatedAt,
        String updatedBy) {
}
