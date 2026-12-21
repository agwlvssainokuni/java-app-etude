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

package cherry.etude.app.core.bizcal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cherry.bizcal.CalendarNotFoundException;
import cherry.bizcal.yaml.YamlCalendarSource;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CalendarCatalogTest {

    final CalendarCatalog catalog = new CalendarCatalog(new YamlCalendarSource(Path.of("../config/bizcal")), "etude");

    @Test
    void 標準カレンダーの_ID_を返す() {
        assertThat(catalog.defaultCalendar()).isEqualTo("etude");
    }

    @Test
    void 業務日付の決め方を返す() {
        assertThat(catalog.isManaged("etude")).isTrue();
        assertThat(catalog.isManaged("jp-standard")).isFalse();
    }

    @Test
    void 期間の休日の名前を休日セットから集める() {
        assertThat(catalog.holidayNames("etude", LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 12)))
                .containsExactly(
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2026, 12, 29), "年末休暇"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2026, 12, 30), "年末休暇"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2026, 12, 31), "年末休暇"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2027, 1, 1), "元日"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2027, 1, 2), "年始休暇"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2027, 1, 3), "年始休暇"),
                        org.assertj.core.api.Assertions.entry(LocalDate.of(2027, 1, 11), "成人の日"));
    }

    @Test
    void カレンダーを探す_なければ空() {
        assertThat(catalog.findCalendar("etude")).hasValueSatisfying(c -> assertThat(c.id()).isEqualTo("etude"));
        assertThat(catalog.findCalendar("no-such")).isEmpty();
    }

    @Test
    void ないカレンダーは例外() {
        assertThatThrownBy(() -> catalog.isManaged("no-such"))
                .isInstanceOf(CalendarNotFoundException.class);
    }
}
