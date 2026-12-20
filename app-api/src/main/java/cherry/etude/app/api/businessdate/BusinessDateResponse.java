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

package cherry.etude.app.api.businessdate;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

/**
 * 業務日付の応答。{@link BusinessDateResponseConverter} が業務日付の状態から作る。
 *
 * @param calendarId   カレンダーの ID
 * @param businessDate 業務日付
 * @param workday      業務日付が営業日なら {@code true}
 * @param yearMonth    業務年月（{@code yyyy-MM}）
 * @param year         業務年（年度）
 * @param managed      業務日付を DB で管理するカレンダーなら {@code true}
 * @param updatedAt    業務日付の更新日時（DB に行がなければ {@code null}）
 * @param updatedBy    業務日付の更新者（DB に行がなければ {@code null}）
 */
public record BusinessDateResponse(String calendarId, LocalDate businessDate, boolean workday, String yearMonth,
        int year, boolean managed, @Nullable OffsetDateTime updatedAt, @Nullable String updatedBy) {
}
