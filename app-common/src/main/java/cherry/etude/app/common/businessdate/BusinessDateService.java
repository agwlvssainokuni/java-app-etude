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

package cherry.etude.app.common.businessdate;

import cherry.bizcal.Bizcal;
import cherry.bizcal.CalendarNotFoundException;
import cherry.bizcal.definition.CalendarDefinition;
import cherry.etude.app.core.bizcal.CalendarCatalog;
import cherry.etude.app.core.validation.BusinessValidationException;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.transaction.annotation.Transactional;

/**
 * 業務日付の参照と更新（画面・API・バッチで共有する）。更新は業務チェックをしてから保存する。
 *
 * <p>メソッドがトランザクションの境界（参照は読み取り専用）。
 */
public class BusinessDateService {

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;
    private final MyBatisBusinessDateStore store;

    /**
     * サービスを作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     * @param store   業務日付の保存先
     */
    public BusinessDateService(Bizcal bizcal, CalendarCatalog catalog, MyBatisBusinessDateStore store) {
        this.bizcal = bizcal;
        this.catalog = catalog;
        this.store = store;
    }

    /**
     * 業務日付の状態を返す。
     *
     * @param calendar カレンダーの ID（{@code null} なら標準カレンダー）
     * @return 業務日付の状態
     * @throws CalendarNotFoundException カレンダーがない場合
     */
    @Transactional(readOnly = true)
    public BusinessDateStatus status(@Nullable String calendar) {
        String id = calendar == null ? catalog.defaultCalendar() : calendar;
        LocalDate today = bizcal.today(id);
        Optional<BusinessDateRecord> record = store.find(id);
        return new BusinessDateStatus(id, today, bizcal.isWorkday(id, today), bizcal.yearMonth(id, today),
                bizcal.year(id, today), catalog.isManaged(id),
                record.map(BusinessDateRecord::updatedAt).orElse(null),
                record.map(BusinessDateRecord::updatedBy).orElse(null));
    }

    /**
     * 保存している業務日付の行を返す（業務カレンダーで求めない。managed 方式で、まだ行がない場合は空）。
     *
     * @param calendarId カレンダーの ID
     * @return 保存している行。なければ空
     */
    @Transactional(readOnly = true)
    public Optional<BusinessDateRecord> find(String calendarId) {
        return store.find(calendarId);
    }

    /**
     * 業務日付を更新する。
     *
     * <p>業務チェック：managed 方式のカレンダーであること（{@code calendar.managed}）、日付があること（{@code date.required}）、
     * 日付がカレンダーの有効範囲内であること（{@code date.coverage}）。
     *
     * @param calendar  カレンダーの ID（{@code null} なら標準カレンダー）
     * @param date      業務日付
     * @param updatedBy 更新者
     * @return 保存した行
     * @throws BusinessValidationException 業務チェックのエラーがある場合
     * @throws CalendarNotFoundException   カレンダーがない場合
     */
    @Transactional
    public BusinessDateRecord update(@Nullable String calendar, @Nullable LocalDate date, String updatedBy) {
        String id = calendar == null ? catalog.defaultCalendar() : calendar;
        CalendarDefinition definition = catalog.calendar(id);
        BusinessValidationException.throwIfErrors(BusinessDateUpdateRules.SPEC.newSession()
                .validate(new BusinessDateUpdateRules(date, definition.coverage(), catalog.isManaged(id))));
        return store.save(id, Objects.requireNonNull(date), updatedBy); // 業務チェックで必須を確かめた
    }
}
