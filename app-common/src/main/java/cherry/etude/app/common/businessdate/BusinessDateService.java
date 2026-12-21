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
import cherry.bizval.Violation;
import cherry.etude.app.core.bizcal.CalendarCatalog;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

/**
 * 業務日付の参照と更新（画面・API・バッチで共有する）。更新は業務チェックをしてから保存する。
 *
 * <p>カレンダーの ID は必須。省略時に標準カレンダーを補うのは呼び出し元（入口）。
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
     * @param id カレンダーの ID（省略時の標準カレンダーの補いは呼び出し元がする）
     * @return 業務日付の状態
     * @throws CalendarNotFoundException カレンダーがない場合
     */
    @Transactional(readOnly = true)
    public BusinessDateStatus status(String id) {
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
     * 業務日付を更新する。業務チェックのエラーは例外にせず {@link UpdateBusinessDateResult.Rejected} で返す。
     *
     * <p>業務チェック（{@link UpdateBusinessDateRules}）の前に、指示のカレンダーの定義を 1 回だけ照会する。
     *
     * @param command 更新の指示（単項目チェックと標準カレンダーの補いは呼び出し元が済ませる）
     * @return 更新した行、または業務チェックの違反
     */
    @Transactional
    public UpdateBusinessDateResult update(UpdateBusinessDateCommand command) {
        CalendarDefinition calendar = catalog.findCalendar(command.calendarId()).orElse(null);
        List<Violation> violations = UpdateBusinessDateRules.SPEC.newSession()
                .validate(new UpdateBusinessDateRules(command.date(), calendar));
        if (Violation.hasErrors(violations)) {
            return new UpdateBusinessDateResult.Rejected(violations);
        }
        return new UpdateBusinessDateResult.Updated(
                store.save(command.calendarId(), command.date(), command.updatedBy()));
    }
}
