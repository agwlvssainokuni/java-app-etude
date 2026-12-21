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

package cherry.etude.app.web.businessdate;

import cherry.bizcal.Bizcal;
import cherry.bizval.Violation;
import cherry.etude.app.common.businessdate.BusinessDateService;
import cherry.etude.app.common.businessdate.UpdateBusinessDateCommand;
import cherry.etude.app.common.businessdate.UpdateBusinessDateResult;
import cherry.etude.app.core.bizcal.CalendarCatalog;
import cherry.etude.app.core.online.FunctionId;
import java.time.LocalDate;
import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * 業務日付の変更の画面（ロール {@code ADMIN}）。業務チェックのエラーは画面に出す。
 */
@Controller
@RequestMapping("/business-date")
@FunctionId("web-business-date")
@PreAuthorize("hasRole('ADMIN')")
public class BusinessDateEditController {

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;
    private final BusinessDateService service;

    /**
     * Controller を作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     * @param service 業務日付の更新
     */
    public BusinessDateEditController(Bizcal bizcal, CalendarCatalog catalog, BusinessDateService service) {
        this.bizcal = bizcal;
        this.catalog = catalog;
        this.service = service;
    }

    /**
     * 変更の画面を出す。
     *
     * @param model モデル
     * @return 画面
     */
    @GetMapping
    public String form(Model model) {
        LocalDate today = bizcal.today(catalog.defaultCalendar());
        model.addAttribute("calendarId", catalog.defaultCalendar());
        model.addAttribute("businessDate", today);
        model.addAttribute("date", today);
        return "business-date";
    }

    /**
     * 業務日付を変更する。更新者は {@code web/<利用者名>}。カレンダーは標準カレンダー。
     *
     * @param date           新しい業務日付
     * @param authentication 認証
     * @param model          モデル
     * @param redirect       リダイレクト先へ渡す値
     * @return 画面（エラーがあれば）、または成功したらトップ画面へのリダイレクト
     */
    @PostMapping
    public String update(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Nullable LocalDate date, Authentication authentication, Model model, RedirectAttributes redirect) {
        if (date == null) {
            return formWithErrors(model, null, List.of("業務日付を指定してください"));
        }
        UpdateBusinessDateCommand command =
                new UpdateBusinessDateCommand(catalog.defaultCalendar(), date, "web/" + authentication.getName());
        return switch (service.update(command)) {
            case UpdateBusinessDateResult.Updated(var saved) -> {
                redirect.addFlashAttribute("message", "業務日付を " + saved.businessDate() + " に変更しました");
                yield "redirect:/";
            }
            case UpdateBusinessDateResult.Rejected(var violations) -> formWithErrors(model, date,
                    violations.stream().filter(Violation::isError).map(Violation::message).toList());
        };
    }

    private String formWithErrors(Model model, @Nullable LocalDate date, List<String> errors) {
        model.addAttribute("calendarId", catalog.defaultCalendar());
        model.addAttribute("businessDate", bizcal.today(catalog.defaultCalendar()));
        model.addAttribute("date", date);
        model.addAttribute("errors", errors);
        return "business-date";
    }
}
