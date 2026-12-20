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

import cherry.bizcal.definition.DateRange;
import cherry.bizval.Field;
import cherry.bizval.ValidationSpec;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * 業務日付の更新の業務チェック。
 *
 * @param date     業務日付
 * @param coverage カレンダーの有効範囲
 * @param managed  業務日付を DB で管理するカレンダーなら {@code true}
 */
record UpdateRules(@Nullable LocalDate date, DateRange coverage, boolean managed) {

    static final Field<UpdateRules, LocalDate> DATE = Field.of("date", "業務日付", UpdateRules::date);
    static final Field<UpdateRules, DateRange> COVERAGE = Field.of("coverage", "有効範囲", UpdateRules::coverage);

    static final ValidationSpec<UpdateRules> SPEC = ValidationSpec.<UpdateRules>builder()
            .rule("calendar.managed", "業務日付を DB で管理する（managed の）カレンダーであること", UpdateRules::managed)
            .message("業務日付を DB で管理する（managed の）カレンダーでないので、更新できません")
            .required(DATE, "date.required", "業務日付を指定すること")
            .rule(DATE, COVERAGE, "date.coverage", "カレンダーの有効範囲内であること", (d, c) -> c.contains(d))
            .message("業務日付がカレンダーの有効範囲の外です")
            .build();
}
