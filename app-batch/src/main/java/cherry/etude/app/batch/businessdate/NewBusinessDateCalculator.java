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

import cherry.bizcal.AdjustMethod;
import cherry.bizcal.Bizcal;
import cherry.etude.app.batch.businessdate.BusinessDateRequest.Unit;
import java.time.LocalDate;

/**
 * 更新する業務日付を、実日付とずれから求める。
 *
 * <ul>
 *   <li>暦日（{@code unit=day}）：実日付 ± {@code offset} 日</li>
 *   <li>営業日（{@code unit=workday}）：{@code offset} が正なら実日付より後の {@code offset} 番目の営業日、
 *       負なら実日付より前の {@code -offset} 番目の営業日、0 なら実日付（休業日なら翌営業日）</li>
 * </ul>
 */
final class NewBusinessDateCalculator {

    private final Bizcal bizcal;

    NewBusinessDateCalculator(Bizcal bizcal) {
        this.bizcal = bizcal;
    }

    LocalDate calculate(String calendarId, LocalDate realDate, int offset, Unit unit) {
        if (unit == Unit.DAY) {
            return realDate.plusDays(offset);
        }
        if (offset > 0) {
            return bizcal.getNextWorkday(calendarId, realDate.plusDays(1), offset);
        }
        if (offset < 0) {
            return bizcal.getPreviousWorkday(calendarId, realDate.minusDays(1), -offset);
        }
        return bizcal.adjust(calendarId, realDate, AdjustMethod.FOLLOWING);
    }
}
