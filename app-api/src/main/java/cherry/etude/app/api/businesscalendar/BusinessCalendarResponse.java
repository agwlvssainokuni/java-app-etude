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

package cherry.etude.app.api.businesscalendar;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * 営業日カレンダー（業務年 1 年分）の応答。
 *
 * @param calendarId カレンダーの ID
 * @param year       業務年（年度）
 * @param from       業務年の初日
 * @param to         業務年の末日
 * @param workdays   営業日の数
 * @param days       日ごとの営業日・休業日
 */
public record BusinessCalendarResponse(String calendarId, int year, LocalDate from, LocalDate to, int workdays,
        List<Day> days) {

    /**
     * 日ごとの営業日・休業日。
     *
     * @param date    日付
     * @param workday 営業日なら {@code true}
     * @param holiday 休日の名前（休日セットの休日でなければ {@code null}）
     */
    public record Day(LocalDate date, boolean workday, @Nullable String holiday) {
    }
}
