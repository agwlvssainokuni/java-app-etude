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

import cherry.bizcal.definition.DateRange;
import cherry.bizval.Field;
import cherry.bizval.ValidationSpec;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * サブコマンド {@code business-date} の指定（業務チェックの対象）。
 *
 * @param action   操作
 * @param date     更新する日付
 * @param offset   実日付からのずれ
 * @param unit     ずれの単位
 * @param coverage カレンダーの有効範囲
 * @param managed  業務日付を DB で管理するカレンダーなら {@code true}
 */
record BusinessDateRequest(
        Action action,
        @Nullable LocalDate date,
        @Nullable Integer offset,
        @Nullable Unit unit,
        DateRange coverage,
        boolean managed) {

    /** 操作。 */
    enum Action {
        /** 参照。 */
        SHOW,
        /** 更新。 */
        UPDATE
    }

    /** ずれの単位。 */
    enum Unit {
        /** 暦日。 */
        DAY,
        /** 営業日。 */
        WORKDAY
    }

    static final Field<BusinessDateRequest, LocalDate> DATE = Field.of("date", "date", BusinessDateRequest::date);
    static final Field<BusinessDateRequest, Integer> OFFSET = Field.of("offset", "offset", BusinessDateRequest::offset);
    static final Field<BusinessDateRequest, Unit> UNIT = Field.of("unit", "unit", BusinessDateRequest::unit);
    static final Field<BusinessDateRequest, DateRange> COVERAGE =
            Field.of("coverage", "有効範囲", BusinessDateRequest::coverage);

    /** 指定の業務チェック。 */
    static final ValidationSpec<BusinessDateRequest> RULES = ValidationSpec.<BusinessDateRequest>builder()
            .when("参照（action=show）", r -> r.action() == Action.SHOW, b -> b
                    .check(DATE, "date.show", "参照では指定しないこと", v -> false)
                    .message("date は参照（action=show）では指定できません")
                    .check(OFFSET, "offset.show", "参照では指定しないこと", v -> false)
                    .message("offset は参照（action=show）では指定できません")
                    .check(UNIT, "unit.show", "参照では指定しないこと", v -> false)
                    .message("unit は参照（action=show）では指定できません"))
            .when("更新（action=update）", r -> r.action() == Action.UPDATE, b -> b
                    .rule("calendar.managed", "業務日付を DB で管理する（managed の）カレンダーであること",
                            BusinessDateRequest::managed)
                    .message("業務日付を DB で管理する（managed の）カレンダーでないので、更新できません")
                    .rule(DATE, OFFSET, "date-offset.exclusive", "date と offset を同時に指定しないこと", (d, o) -> false)
                    .message("date と offset は同時に指定できません")
                    .rule("unit.with-offset", "unit は offset と一緒に指定すること", r -> r.offset() != null).on(UNIT)
                    .message("unit は offset と一緒に指定してください")
                    .rule(DATE, COVERAGE, "date.coverage", "カレンダーの有効範囲内であること", (d, c) -> c.contains(d))
                    .message("date がカレンダーの有効範囲の外です"))
            .build();
}
