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
import java.time.Year;
import java.time.YearMonth;
import org.jspecify.annotations.Nullable;

/**
 * あるカレンダーの業務日付の状態（業務カレンダーで求めた値と、保存している行の更新日時・更新者）。
 *
 * @param calendarId   カレンダーの ID
 * @param businessDate 業務日付
 * @param workday      業務日付が営業日なら {@code true}
 * @param yearMonth    業務日付を含む業務月
 * @param year         業務日付を含む業務年（年度）
 * @param managed      業務日付を DB で管理する（managed 方式の）カレンダーなら {@code true}
 * @param updatedAt    業務日付の更新日時（DB に行がなければ {@code null}。clock 方式のカレンダーなど）
 * @param updatedBy    業務日付の更新者（DB に行がなければ {@code null}）
 */
public record BusinessDateStatus(String calendarId, LocalDate businessDate, boolean workday, YearMonth yearMonth,
        Year year, boolean managed, @Nullable OffsetDateTime updatedAt, @Nullable String updatedBy) {
}
