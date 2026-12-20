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

package cherry.etude.app.batch.businessdate;

import static cherry.etude.app.batch.support.JapaneseDates.withWeekday;

import cherry.bizcal.Bizcal;
import cherry.bizcal.BizcalException;
import cherry.bizcal.definition.CalendarDefinition;
import cherry.bizval.Violation;
import cherry.etude.app.batch.businessdate.BusinessDateRequest.Action;
import cherry.etude.app.batch.businessdate.BusinessDateRequest.Unit;
import cherry.etude.app.batch.core.CommandContext;
import cherry.etude.app.batch.core.ExitStatus;
import cherry.etude.app.batch.core.BatchCommand;
import cherry.etude.app.batch.core.argument.ArgumentSpec;
import cherry.etude.app.batch.core.argument.Arguments;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.etude.app.common.businessdate.BusinessDateRecord;
import cherry.etude.app.common.businessdate.MyBatisBusinessDateStore;
import java.io.PrintStream;
import java.time.Clock;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 業務日付の参照・更新。
 *
 * <ul>
 *   <li>{@code action=show}（既定）：業務日付と、その業務年月・業務年、最後の更新を出す</li>
 *   <li>{@code action=update}：業務日付を、{@code date} の日付、または実日付 ± {@code offset}（単位は {@code unit}）に更新する。
 *       どちらも省略すると実日付にする。更新できるのは managed 方式のカレンダーだけ</li>
 * </ul>
 */
@Component("BusinessDate")
public class BusinessDate implements BatchCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .enumeration("action", Action.class, Action.SHOW, "show（参照）または update（更新）")
            .string("calendar", "カレンダーの ID（省略時は標準カレンダー）").optional()
            .date("date", "更新する日付（update のとき）").optional()
            .integer("offset", "実日付からのずれ（update のとき。例：-1）").optional().min(-366).max(366)
            .enumeration("unit", Unit.class, "offset の単位（day：暦日、workday：営業日。省略時は day）").optional()
            .build();

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;
    private final MyBatisBusinessDateStore store;
    private final Clock clock;

    /**
     * コマンドを作る。
     *
     * @param bizcal  業務カレンダー
     * @param catalog カレンダー定義
     * @param store   業務日付の保存先
     * @param clock   時計（実日付を求める）
     */
    public BusinessDate(Bizcal bizcal, CalendarCatalog catalog, MyBatisBusinessDateStore store, Clock clock) {
        this.bizcal = bizcal;
        this.catalog = catalog;
        this.store = store;
        this.clock = clock;
    }

    @Override
    public String description() {
        return "業務日付を参照・更新する";
    }

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) {
        Arguments args = context.arguments();
        String calendarId = args.findString("calendar").orElse(catalog.defaultCalendar());
        try {
            CalendarDefinition calendar = catalog.calendar(calendarId);
            BusinessDateRequest request = new BusinessDateRequest(
                    args.getEnum("action", Action.class),
                    args.findDate("date").orElse(null),
                    args.findInteger("offset").orElse(null),
                    args.findEnum("unit", Unit.class).orElse(null),
                    calendar.coverage(),
                    catalog.isManaged(calendarId));
            List<Violation> violations = BusinessDateRequest.RULES.newSession().validate(request);
            if (Violation.hasErrors(violations)) {
                violations.forEach(v -> System.err.println(v.message()));
                return ExitStatus.ERROR;
            }
            return request.action() == Action.SHOW
                    ? show(calendar)
                    : update(calendar, request, "batch/" + context.name());
        } catch (BizcalException e) {
            System.err.println(e.getMessage());
            return ExitStatus.ERROR;
        }
    }

    private ExitStatus show(CalendarDefinition calendar) {
        PrintStream out = System.out;
        String id = calendar.id();
        boolean managed = catalog.isManaged(id);
        LocalDate today = bizcal.today(id);
        out.println("カレンダー: " + id + (managed ? "（業務日付は DB で管理）" : "（業務日付は時計で決まる）"));
        out.println("業務日付: " + withWeekday(today) + (bizcal.isWorkday(id, today) ? " 営業日" : " 休業日"));
        out.println("業務年月: " + bizcal.yearMonth(id, today) + "  業務年: " + bizcal.year(id, today) + " 年度");
        if (managed) {
            store.find(id).ifPresent(r -> out.println("最終更新: "
                    + r.updatedAt().atZoneSameInstant(calendar.timezone()).toOffsetDateTime().truncatedTo(ChronoUnit.SECONDS)
                    + "（" + r.updatedBy() + "）"));
        }
        return ExitStatus.NORMAL;
    }

    private ExitStatus update(CalendarDefinition calendar, BusinessDateRequest request, String updatedBy) {
        String id = calendar.id();
        LocalDate newDate = request.date();
        if (newDate == null) {
            LocalDate realDate = LocalDate.now(clock.withZone(calendar.timezone()));
            int offset = request.offset() == null ? 0 : request.offset();
            Unit unit = request.unit() == null ? Unit.DAY : request.unit();
            newDate = new NewBusinessDateCalculator(bizcal).calculate(id, realDate, offset, unit);
            if (!calendar.coverage().contains(newDate)) {
                System.err.println("求めた日付 " + newDate + " が、カレンダーの有効範囲（" + calendar.coverage() + "）の外です");
                return ExitStatus.ERROR;
            }
        }
        Optional<BusinessDateRecord> before = store.find(id);
        store.save(id, newDate, updatedBy);
        System.out.println("業務日付を更新しました: " + id + " "
                + before.map(r -> withWeekday(r.businessDate())).orElse("（なし）") + " → " + withWeekday(newDate));
        return ExitStatus.NORMAL;
    }
}
