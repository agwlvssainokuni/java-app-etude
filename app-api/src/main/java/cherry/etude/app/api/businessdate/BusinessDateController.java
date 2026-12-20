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

import cherry.etude.app.common.businessdate.BusinessDateRecord;
import cherry.etude.app.common.businessdate.BusinessDateService;
import cherry.etude.app.core.online.FunctionId;
import cherry.etude.app.core.validation.BusinessValidationException;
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

    private final BusinessDateService service;
    private final BusinessDateResponseConverter converter;

    /**
     * Controller を作る。
     *
     * @param service   業務日付の参照と更新
     * @param converter 応答への詰め替え
     */
    public BusinessDateController(BusinessDateService service, BusinessDateResponseConverter converter) {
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
        return converter.toResponse(service.status(calendar));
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
        BusinessDateRecord saved = service.update(request.calendar(), request.date(), "api/" + authentication.getName());
        return converter.toResponse(service.status(saved.calendarId()));
    }
}
