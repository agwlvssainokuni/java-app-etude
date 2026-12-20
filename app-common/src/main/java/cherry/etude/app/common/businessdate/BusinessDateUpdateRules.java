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

import cherry.bizcal.definition.DateRange;
import cherry.bizval.Field;
import cherry.bizval.ValidationSpec;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * 業務日付の更新の業務チェック（画面・API で共有する）。
 *
 * @param date     業務日付
 * @param coverage カレンダーの有効範囲
 * @param managed  業務日付を DB で管理するカレンダーなら {@code true}
 */
record BusinessDateUpdateRules(@Nullable LocalDate date, DateRange coverage, boolean managed) {

    static final Field<BusinessDateUpdateRules, LocalDate> DATE = Field.of("date", "業務日付", BusinessDateUpdateRules::date);
    static final Field<BusinessDateUpdateRules, DateRange> COVERAGE = Field.of("coverage", "有効範囲", BusinessDateUpdateRules::coverage);

    static final ValidationSpec<BusinessDateUpdateRules> SPEC = ValidationSpec.<BusinessDateUpdateRules>builder()
            .rule("calendar.managed", "業務日付を DB で管理する（managed の）カレンダーであること", BusinessDateUpdateRules::managed)
            .message("業務日付を DB で管理する（managed の）カレンダーでないので、更新できません")
            .required(DATE, "date.required", "業務日付を指定すること")
            .rule(DATE, COVERAGE, "date.coverage", "カレンダーの有効範囲内であること", (d, c) -> c.contains(d))
            .message("業務日付がカレンダーの有効範囲の外です")
            .build();
}
