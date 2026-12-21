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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.bizval.Violation;
import cherry.etude.app.core.test.PostgresTestSupport;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class BusinessDateServiceTest extends PostgresTestSupport {

    @Autowired
    BusinessDateService service;

    @Test
    void 業務チェックを通れば保存して_Updated_を返す() {
        LocalDate original = service.find("etude").orElseThrow().businessDate();
        try {
            assertThat(service.update(new UpdateBusinessDateCommand("etude", LocalDate.of(2027, 1, 4), "tester")))
                    .isInstanceOfSatisfying(UpdateBusinessDateResult.Updated.class,
                            u -> assertThat(u.record().businessDate()).isEqualTo(LocalDate.of(2027, 1, 4)));
            assertThat(service.find("etude")).hasValueSatisfying(r -> assertThat(r.updatedBy()).isEqualTo("tester"));
        } finally {
            service.update(new UpdateBusinessDateCommand("etude", original, "tester"));
        }
    }

    @Test
    void ないカレンダーは_calendar_exists_だけで後のルールは評価しない() {
        assertThat(service.update(new UpdateBusinessDateCommand("no-such", LocalDate.of(2027, 1, 4), "tester")))
                .isInstanceOfSatisfying(UpdateBusinessDateResult.Rejected.class, r -> assertThat(r.violations())
                        .extracting(Violation::ruleId).containsExactly("calendar.exists"));
    }

    @Test
    void managed_でないカレンダーは_calendar_managed_だけで有効範囲は評価しない() {
        assertThat(service.update(new UpdateBusinessDateCommand("jp-standard", LocalDate.of(2051, 1, 4), "tester")))
                .isInstanceOfSatisfying(UpdateBusinessDateResult.Rejected.class, r -> assertThat(r.violations())
                        .extracting(Violation::ruleId).containsExactly("calendar.managed"));
        assertThat(service.find("jp-standard")).isEmpty();
    }

    @Test
    void 有効範囲の外は_date_coverage() {
        assertThat(service.update(new UpdateBusinessDateCommand("etude", LocalDate.of(2051, 1, 4), "tester")))
                .isInstanceOfSatisfying(UpdateBusinessDateResult.Rejected.class, r -> assertThat(r.violations())
                        .extracting(Violation::ruleId).containsExactly("date.coverage"));
    }
}
