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

package cherry.etude.app.web.businesscalendar;

import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * 営業日カレンダーの 1 か月分（画面の表）。
 *
 * @param title    見出し（{@code yyyy-MM}）
 * @param workdays 営業日の数（業務年の中だけ）
 * @param weeks    週ごとの日（日曜始まり。月の前後の空きは {@link Day#date()} が {@code null}）
 * @param holidays 休日の名前（{@code 4/29（水）昭和の日} の形）
 */
public record CalendarMonth(String title, int workdays, List<List<Day>> weeks, List<String> holidays) {

    /**
     * 表の 1 日。
     *
     * @param date    日付（空きなら {@code null}）
     * @param inYear  業務年の中なら {@code true}
     * @param workday 営業日なら {@code true}
     * @param today   業務日付なら {@code true}
     * @param holiday 休日の名前（なければ {@code null}）
     */
    public record Day(@Nullable LocalDate date, boolean inYear, boolean workday, boolean today,
            @Nullable String holiday) {

        static final Day EMPTY = new Day(null, false, false, false, null);
    }
}
