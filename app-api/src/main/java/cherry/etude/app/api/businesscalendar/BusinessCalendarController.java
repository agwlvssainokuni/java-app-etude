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

import cherry.bizcal.Bizcal;
import cherry.etude.app.api.businesscalendar.BusinessCalendarResponse.Day;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.etude.app.common.web.FunctionId;
import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 営業日カレンダーの API（ロール {@code USER}）。
 */
@RestController
@FunctionId("api-business-calendar")
public class BusinessCalendarController {

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;

    /**
     * Controller を作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     */
    public BusinessCalendarController(Bizcal bizcal, CalendarCatalog catalog) {
        this.bizcal = bizcal;
        this.catalog = catalog;
    }

    /**
     * 業務年 1 年分の営業日カレンダーを返す。
     *
     * @param year     年度（省略時は業務日付を含む年度）
     * @param calendar カレンダーの ID（省略時は標準カレンダー）
     * @return 営業日カレンダー
     */
    @GetMapping("/api/business-calendar")
    @PreAuthorize("hasRole('USER')")
    public BusinessCalendarResponse get(@RequestParam(required = false) @Nullable Integer year,
            @RequestParam(required = false) @Nullable String calendar) {
        String id = calendar == null ? catalog.defaultCalendar() : calendar;
        Year y = year == null ? bizcal.year(id) : Year.of(year);
        LocalDate from = bizcal.firstDayOfYear(id, y);
        LocalDate to = bizcal.lastDayOfYear(id, y);
        Map<LocalDate, String> holidays = catalog.holidayNames(id, from, to);
        List<Day> days = new ArrayList<>();
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            days.add(new Day(d, bizcal.isWorkday(id, d), holidays.get(d)));
        }
        return new BusinessCalendarResponse(id, y.getValue(), from, to, bizcal.getNumberOfWorkday(id, from, to), days);
    }
}
