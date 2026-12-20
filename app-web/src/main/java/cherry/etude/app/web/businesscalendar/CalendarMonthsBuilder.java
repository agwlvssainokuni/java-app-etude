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

import cherry.bizcal.Bizcal;
import cherry.etude.app.web.businesscalendar.CalendarMonth.Day;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 業務年 1 年分の営業日カレンダーを、月ごとの表（日曜始まり）に組み立てる。 */
final class CalendarMonthsBuilder {

    private final Bizcal bizcal;
    private final String calendarId;

    CalendarMonthsBuilder(Bizcal bizcal, String calendarId) {
        this.bizcal = bizcal;
        this.calendarId = calendarId;
    }

    List<CalendarMonth> build(LocalDate first, LocalDate last, LocalDate today, Map<LocalDate, String> holidays) {
        List<CalendarMonth> months = new ArrayList<>();
        for (YearMonth m = YearMonth.from(first); !m.isAfter(YearMonth.from(last)); m = m.plusMonths(1)) {
            LocalDate from = m.atDay(1).isBefore(first) ? first : m.atDay(1);
            LocalDate to = m.atEndOfMonth().isAfter(last) ? last : m.atEndOfMonth();
            months.add(new CalendarMonth(m.toString(), bizcal.getNumberOfWorkday(calendarId, from, to),
                    weeks(m, from, to, today, holidays), holidayNames(from, to, holidays)));
        }
        return months;
    }

    private List<List<Day>> weeks(YearMonth month, LocalDate from, LocalDate to, LocalDate today,
            Map<LocalDate, String> holidays) {
        List<List<Day>> weeks = new ArrayList<>();
        List<Day> week = new ArrayList<>();
        for (int i = 0; i < month.atDay(1).getDayOfWeek().getValue() % 7; i++) {
            week.add(Day.EMPTY);
        }
        for (LocalDate d = month.atDay(1); !d.isAfter(month.atEndOfMonth()); d = d.plusDays(1)) {
            boolean inYear = !d.isBefore(from) && !d.isAfter(to);
            week.add(new Day(d, inYear, inYear && bizcal.isWorkday(calendarId, d), d.equals(today), holidays.get(d)));
            if (d.getDayOfWeek() == DayOfWeek.SATURDAY) {
                weeks.add(week);
                week = new ArrayList<>();
            }
        }
        if (!week.isEmpty()) {
            while (week.size() < 7) {
                week.add(Day.EMPTY);
            }
            weeks.add(week);
        }
        return weeks;
    }

    private static List<String> holidayNames(LocalDate from, LocalDate to, Map<LocalDate, String> holidays) {
        List<String> names = new ArrayList<>();
        holidays.forEach((date, name) -> {
            if (!date.isBefore(from) && !date.isAfter(to)) {
                names.add(date.getMonthValue() + "/" + date.getDayOfMonth() + "（"
                        + date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.JAPANESE) + "）" + name);
            }
        });
        return names;
    }
}
