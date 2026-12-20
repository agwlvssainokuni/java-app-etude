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

package cherry.etude.app.web.top;

import cherry.bizcal.Bizcal;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.etude.app.common.web.FunctionId;
import java.time.LocalDate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * トップ画面。業務日付と、各画面への入口を出す。
 */
@Controller
@FunctionId("web-top")
public class TopController {

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;

    /**
     * Controller を作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     */
    public TopController(Bizcal bizcal, CalendarCatalog catalog) {
        this.bizcal = bizcal;
        this.catalog = catalog;
    }

    /**
     * トップ画面を出す。
     *
     * @param model モデル
     * @return 画面
     */
    @GetMapping("/")
    public String top(Model model) {
        String id = catalog.defaultCalendar();
        LocalDate today = bizcal.today(id);
        model.addAttribute("calendarId", id);
        model.addAttribute("businessDate", today);
        model.addAttribute("workday", bizcal.isWorkday(id, today));
        model.addAttribute("yearMonth", bizcal.yearMonth(id, today));
        model.addAttribute("year", bizcal.year(id, today));
        return "top";
    }

    /**
     * ログアウトした後の画面を出す（ログインしていなくても見られる）。
     *
     * @return 画面
     */
    @GetMapping("/logged-out")
    public String loggedOut() {
        return "logged-out";
    }
}
