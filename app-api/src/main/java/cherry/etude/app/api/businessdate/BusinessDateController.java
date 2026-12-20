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

import cherry.bizcal.Bizcal;
import cherry.bizcal.definition.CalendarDefinition;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.etude.app.common.businessdate.JdbcBusinessDateStore;
import cherry.etude.app.common.validation.BusinessValidationException;
import cherry.etude.app.common.web.FunctionId;
import java.time.LocalDate;
import java.util.Objects;
import org.jspecify.annotations.Nullable;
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

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;
    private final JdbcBusinessDateStore store;

    /**
     * Controller を作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     * @param store   業務日付の保存先
     */
    public BusinessDateController(Bizcal bizcal, CalendarCatalog catalog, JdbcBusinessDateStore store) {
        this.bizcal = bizcal;
        this.catalog = catalog;
        this.store = store;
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
        return response(calendar == null ? catalog.defaultCalendar() : calendar);
    }

    /**
     * 業務日付を更新する。更新者は {@code api/<利用者名>}。
     *
     * @param request        更新の要求
     * @param authentication 認証
     * @return 更新後の業務日付
     * @throws BusinessValidationException 業務チェックのエラーがある場合
     */
    @PutMapping
    @PreAuthorize("hasRole('ADMIN')")
    public BusinessDateResponse update(@RequestBody UpdateBusinessDateRequest request, Authentication authentication) {
        String id = request.calendar() == null ? catalog.defaultCalendar() : request.calendar();
        CalendarDefinition calendar = catalog.calendar(id);
        BusinessValidationException.throwIfErrors(UpdateRules.SPEC.newSession()
                .validate(new UpdateRules(request.date(), calendar.coverage(), catalog.isManaged(id))));
        LocalDate date = Objects.requireNonNull(request.date()); // 業務チェックで必須を確かめた
        store.save(id, date, "api/" + authentication.getName());
        return response(id);
    }

    private BusinessDateResponse response(String id) {
        LocalDate today = bizcal.today(id);
        return new BusinessDateResponse(id, today, bizcal.isWorkday(id, today),
                bizcal.yearMonth(id, today).toString(), bizcal.year(id, today).getValue(), catalog.isManaged(id));
    }
}
