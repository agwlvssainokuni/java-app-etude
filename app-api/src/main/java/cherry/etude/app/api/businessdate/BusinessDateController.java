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

package cherry.etude.app.api.businessdate;

import cherry.etude.app.api.error.ApiProblems;
import cherry.etude.app.common.businessdate.BusinessDateService;
import cherry.etude.app.common.businessdate.UpdateBusinessDateCommand;
import cherry.etude.app.common.businessdate.UpdateBusinessDateResult;
import cherry.etude.app.core.bizcal.CalendarCatalog;
import cherry.etude.app.core.online.FunctionId;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 業務日付の API。参照はロール {@code USER}、更新はロール {@code ADMIN}。
 */
@RestController
@RequestMapping("/api/business-date")
@FunctionId("api-business-date")
public class BusinessDateController {

    private final CalendarCatalog catalog;
    private final BusinessDateService service;
    private final BusinessDateResponseConverter converter;

    /**
     * Controller を作る。
     *
     * @param catalog   カレンダー定義（省略時の標準カレンダー）
     * @param service   業務日付の参照と更新
     * @param converter 応答への詰め替え
     */
    public BusinessDateController(CalendarCatalog catalog, BusinessDateService service,
            BusinessDateResponseConverter converter) {
        this.catalog = catalog;
        this.service = service;
        this.converter = converter;
    }

    /**
     * 業務日付を返す。
     *
     * @param calendar カレンダーの ID（省略時は標準カレンダー）
     * @return 業務日付
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public BusinessDateResponse get(@RequestParam(required = false) @Nullable String calendar) {
        return converter.toResponse(service.status(calendar == null ? catalog.defaultCalendar() : calendar));
    }

    /**
     * 業務日付を更新する。更新者は {@code api/<利用者名>}。
     *
     * <p>単項目チェックのエラーは 400、業務チェックのエラーは 422（どちらも Problem Details）。
     *
     * @param request        更新の要求（カレンダーの省略時は標準カレンダー）
     * @param authentication 認証
     * @return 更新後の業務日付、またはエラー
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@RequestBody UpdateBusinessDateRequest request, Authentication authentication) {
        LocalDate date = request.date();
        if (date == null) {
            return ResponseEntity.of(ApiProblems.invalidInput("date.required", "date", "業務日付を指定してください")).build();
        }
        String calendarId = request.calendar() == null ? catalog.defaultCalendar() : request.calendar();
        UpdateBusinessDateCommand command = new UpdateBusinessDateCommand(calendarId, date, "api/" + authentication.getName());
        return switch (service.update(command)) {
            case UpdateBusinessDateResult.Updated(var saved) ->
                    ResponseEntity.ok(converter.toResponse(service.status(saved.calendarId())));
            case UpdateBusinessDateResult.Rejected(var violations) ->
                    ResponseEntity.of(ApiProblems.rejected(violations)).build();
        };
    }
}
