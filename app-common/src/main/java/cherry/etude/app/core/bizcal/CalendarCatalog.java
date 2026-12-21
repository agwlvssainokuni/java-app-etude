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

package cherry.etude.app.core.bizcal;

import cherry.bizcal.CalendarNotFoundException;
import cherry.bizcal.definition.BusinessDateSource;
import cherry.bizcal.definition.CalendarDefinition;
import cherry.bizcal.definition.CalendarDefinitions;
import cherry.bizcal.definition.Holiday;
import cherry.bizcal.definition.HolidaySetDefinition;
import cherry.bizcal.spi.CalendarSource;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * カレンダー定義そのものへの問い合わせ。{@link cherry.bizcal.Bizcal} が答えない事柄（業務日付の決め方、休日の名前など）を、
 * 同じ定義の供給元から読んで答える。
 *
 * <p>問い合わせのたびに供給元から読む。頻繁に呼ぶ処理では、結果を手元に持って使う。
 */
public class CalendarCatalog {

    private final CalendarSource source;
    private final String defaultCalendar;

    /**
     * カタログを作る。
     *
     * @param source          定義の供給元（{@link cherry.bizcal.Bizcal} と同じもの）
     * @param defaultCalendar 標準カレンダーの ID
     */
    public CalendarCatalog(CalendarSource source, String defaultCalendar) {
        this.source = source;
        this.defaultCalendar = defaultCalendar;
    }

    /**
     * 標準カレンダーの ID を返す。
     *
     * @return 標準カレンダーの ID
     */
    public String defaultCalendar() {
        return defaultCalendar;
    }

    /**
     * カレンダーの定義を返す。
     *
     * @param calendarId カレンダーの ID
     * @return 定義
     * @throws CalendarNotFoundException カレンダーがない場合
     */
    public CalendarDefinition calendar(String calendarId) {
        return find(source.load(), calendarId);
    }

    /**
     * カレンダーの定義を探す（なくても例外にしない）。業務チェックの前の照会に使う。
     *
     * @param calendarId カレンダーの ID
     * @return 定義。なければ空
     */
    public Optional<CalendarDefinition> findCalendar(String calendarId) {
        return source.load().calendars().stream()
                .filter(c -> c.id().equals(calendarId))
                .findFirst();
    }

    /**
     * 業務日付を保存先で管理する（managed 方式の）カレンダーかを返す。
     *
     * @param calendarId カレンダーの ID
     * @return managed 方式なら {@code true}
     * @throws CalendarNotFoundException カレンダーがない場合
     */
    public boolean isManaged(String calendarId) {
        return calendar(calendarId).businessDate().source() == BusinessDateSource.MANAGED;
    }

    /**
     * 期間（両端を含む）の休日の名前を返す。カレンダーが参照する休日セットから集める。
     * 名前のない休日は空文字、同じ日が複数の休日セットにあれば名前を「・」でつなぐ。
     *
     * @param calendarId カレンダーの ID
     * @param from       期間の初日
     * @param to         期間の末日
     * @return 日付 → 休日の名前（日付の順）
     * @throws CalendarNotFoundException カレンダーがない場合
     */
    public Map<LocalDate, String> holidayNames(String calendarId, LocalDate from, LocalDate to) {
        CalendarDefinitions definitions = source.load();
        CalendarDefinition calendar = find(definitions, calendarId);
        Map<LocalDate, String> names = new TreeMap<>();
        for (HolidaySetDefinition set : definitions.holidaySets()) {
            if (!calendar.workdays().holidaySets().contains(set.id())) {
                continue;
            }
            for (Holiday holiday : set.dates()) {
                if (holiday.date().isBefore(from) || holiday.date().isAfter(to)) {
                    continue;
                }
                String name = holiday.name() == null ? "" : holiday.name();
                names.merge(holiday.date(), name, CalendarCatalog::joinNames);
            }
        }
        return names;
    }

    private static String joinNames(String a, String b) {
        if (a.isEmpty()) {
            return b;
        }
        if (b.isEmpty()) {
            return a;
        }
        return a + "・" + b;
    }

    private static CalendarDefinition find(CalendarDefinitions definitions, String calendarId) {
        return definitions.calendars().stream()
                .filter(c -> c.id().equals(calendarId))
                .findFirst()
                .orElseThrow(() -> new CalendarNotFoundException(calendarId));
    }
}
