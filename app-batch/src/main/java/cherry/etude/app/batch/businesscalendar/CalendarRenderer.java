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

package cherry.etude.app.batch.businesscalendar;

import static cherry.etude.app.batch.support.JapaneseDates.weekday;

import cherry.bizcal.Bizcal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 業務年 1 年分の営業日カレンダーを、月ごとの表（日曜始まり）の文字列にする。休業日は {@code [ 5]} のように括弧で囲む。
 */
final class CalendarRenderer {

    private static final String HEADER = " 日  月  火  水  木  金  土";
    private static final String BLANK = "    ";

    private final Bizcal bizcal;
    private final String calendarId;

    CalendarRenderer(Bizcal bizcal, String calendarId) {
        this.bizcal = bizcal;
        this.calendarId = calendarId;
    }

    /**
     * 表にする。
     *
     * @param year     業務年
     * @param first    業務年の初日
     * @param last     業務年の末日
     * @param holidays 休日の名前（日付 → 名前）
     * @return 表
     */
    String render(Year year, LocalDate first, LocalDate last, Map<LocalDate, String> holidays) {
        StringBuilder sb = new StringBuilder();
        sb.append("営業日カレンダー: ").append(calendarId).append(' ').append(year).append(" 年度（")
                .append(first).append('〜').append(last).append("） 営業日 ")
                .append(bizcal.getNumberOfWorkday(calendarId, first, last)).append(" 日\n");
        sb.append("[ ] は休業日\n");
        for (YearMonth month = YearMonth.from(first); !month.isAfter(YearMonth.from(last)); month = month.plusMonths(1)) {
            LocalDate from = max(month.atDay(1), first);
            LocalDate to = min(month.atEndOfMonth(), last);
            sb.append('\n').append(month).append("（営業日 ")
                    .append(bizcal.getNumberOfWorkday(calendarId, from, to)).append(" 日）\n");
            sb.append(HEADER).append('\n');
            renderWeeks(sb, month, from, to);
            renderHolidays(sb, from, to, holidays);
        }
        return sb.toString();
    }

    private void renderWeeks(StringBuilder sb, YearMonth month, LocalDate from, LocalDate to) {
        StringBuilder line = new StringBuilder();
        int column = month.atDay(1).getDayOfWeek().getValue() % 7; // 日曜を 0 にする
        line.append(BLANK.repeat(column));
        for (LocalDate d = month.atDay(1); !d.isAfter(month.atEndOfMonth()); d = d.plusDays(1)) {
            line.append(cell(d, from, to));
            if (d.getDayOfWeek() == DayOfWeek.SATURDAY) {
                sb.append(line.toString().stripTrailing()).append('\n');
                line.setLength(0);
            }
        }
        if (!line.isEmpty()) {
            sb.append(line.toString().stripTrailing()).append('\n');
        }
    }

    private String cell(LocalDate date, LocalDate from, LocalDate to) {
        if (date.isBefore(from) || date.isAfter(to)) {
            return BLANK; // 業務年の外
        }
        String format = bizcal.isWorkday(calendarId, date) ? " %2d " : "[%2d]";
        return String.format(Locale.ROOT, format, date.getDayOfMonth());
    }

    private static void renderHolidays(StringBuilder sb, LocalDate from, LocalDate to, Map<LocalDate, String> holidays) {
        List<String> names = new ArrayList<>();
        holidays.forEach((date, name) -> {
            if (!date.isBefore(from) && !date.isAfter(to)) {
                names.add(date.getMonthValue() + "/" + date.getDayOfMonth() + "（" + weekday(date) + "）" + name);
            }
        });
        if (!names.isEmpty()) {
            sb.append("休日: ").append(String.join("、", names)).append('\n');
        }
    }

    private static LocalDate max(LocalDate a, LocalDate b) {
        return a.isAfter(b) ? a : b;
    }

    private static LocalDate min(LocalDate a, LocalDate b) {
        return a.isBefore(b) ? a : b;
    }
}
