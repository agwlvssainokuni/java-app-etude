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
import cherry.bizcal.BizcalException;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.etude.app.common.web.FunctionId;
import java.time.LocalDate;
import java.time.Year;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 営業日カレンダーの画面。業務年 1 年分を月ごとの表で出す（既定は今年度）。
 */
@Controller
@FunctionId("web-business-calendar")
public class BusinessCalendarPageController {

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;

    /**
     * Controller を作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     */
    public BusinessCalendarPageController(Bizcal bizcal, CalendarCatalog catalog) {
        this.bizcal = bizcal;
        this.catalog = catalog;
    }

    /**
     * 営業日カレンダーを出す。
     *
     * @param year  年度（省略時は業務日付を含む年度）
     * @param model モデル
     * @return 画面
     */
    @GetMapping("/business-calendar")
    public String show(@RequestParam(required = false) @Nullable Integer year, Model model) {
        String id = catalog.defaultCalendar();
        LocalDate today = bizcal.today(id);
        Year y = year == null ? bizcal.year(id, today) : Year.of(year);
        model.addAttribute("calendarId", id);
        model.addAttribute("year", y.getValue());
        try {
            LocalDate first = bizcal.firstDayOfYear(id, y);
            LocalDate last = bizcal.lastDayOfYear(id, y);
            model.addAttribute("first", first);
            model.addAttribute("last", last);
            model.addAttribute("workdays", bizcal.getNumberOfWorkday(id, first, last));
            model.addAttribute("months", new CalendarMonthsBuilder(bizcal, id)
                    .build(first, last, today, catalog.holidayNames(id, first, last)));
        } catch (BizcalException e) {
            model.addAttribute("error", e.getMessage());
        }
        return "business-calendar";
    }
}
