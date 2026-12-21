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

import cherry.bizcal.definition.BusinessDateSource;
import cherry.bizcal.definition.CalendarDefinition;
import cherry.bizval.Field;
import cherry.bizval.ValidationSpec;
import java.time.LocalDate;
import org.jspecify.annotations.Nullable;

/**
 * 業務日付の更新の業務チェック（仕様書の業務チェックの一覧と同じ順に並べる）。
 *
 * <p>検査の対象は、指示の値と、Service が業務チェックの前に照会したカレンダー定義。ルールは照会しない。
 *
 * @param date     新しい業務日付
 * @param calendar 指示のカレンダーの定義（なければ {@code null}）
 */
record UpdateBusinessDateRules(LocalDate date, @Nullable CalendarDefinition calendar) {

    static final Field<UpdateBusinessDateRules, LocalDate> DATE =
            Field.of("date", "業務日付", UpdateBusinessDateRules::date);
    static final Field<UpdateBusinessDateRules, CalendarDefinition> CALENDAR =
            Field.of("calendar", "カレンダー", UpdateBusinessDateRules::calendar);

    static final ValidationSpec<UpdateBusinessDateRules> SPEC = ValidationSpec.<UpdateBusinessDateRules>builder()
            .required(CALENDAR, "calendar.exists", "カレンダーがあること")
            .message("カレンダーがありません")
            .check(CALENDAR, "calendar.managed", "業務日付を DB で管理する（managed の）カレンダーであること",
                    c -> c.businessDate().source() == BusinessDateSource.MANAGED)
            .message("業務日付を DB で管理する（managed の）カレンダーでないので、更新できません")
            .rule(DATE, CALENDAR, "date.coverage", "カレンダーの有効範囲内であること", (d, c) -> c.coverage().contains(d))
            .message("業務日付がカレンダーの有効範囲の外です")
            .build();
}
