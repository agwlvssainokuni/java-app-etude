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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.etude.app.batch.BatchTestSupport;
import cherry.etude.app.batch.core.testing.BatchResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BusinessDateTest extends BatchTestSupport {

    @BeforeEach
    void 業務日付を_2026_12_18_にしておく() {
        assertThat(tester().run("business-date", "action=update", "date=2026-12-18").exitCode()).isZero();
    }

    @Test
    void 参照する() {
        BatchResult result = tester().run("business-date");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out())
                .contains("カレンダー: etude（業務日付は DB で管理）")
                .contains("業務日付: 2026-12-18（金） 営業日")
                .contains("業務年月: 2026-12  業務年: 2026 年度")
                .contains("（batch/business-date）");
    }

    @Test
    void 時計で決まるカレンダーも参照できる() {
        BatchResult result = tester().run("business-date", "calendar=jp-standard");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("業務日付: 2026-12-21（月） 営業日").doesNotContain("最終更新");
    }

    @Test
    void 指定した日付に更新する() {
        BatchResult result = tester().run("business-date", "action=update", "date=2027-01-04");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("業務日付を更新しました: etude 2026-12-18（金） → 2027-01-04（月）");
    }

    @Test
    void 省略すると実日付に更新する() {
        assertThat(tester().run("business-date", "action=update").out())
                .contains("→ 2026-12-21（月）");
    }

    @Test
    void 実日付から暦日でずらす() {
        assertThat(tester().run("business-date", "action=update", "offset=-1").out())
                .contains("→ 2026-12-20（日）");
        assertThat(tester().run("business-date", "action=update", "offset=12", "unit=day").out())
                .contains("→ 2027-01-02（土）");
    }

    @Test
    void 実日付から営業日でずらす() {
        // 2026-12-21（月）の 1 営業日前は 12-18（金）、7 営業日後は年末年始を飛ばして 2027-01-05（火）
        assertThat(tester().run("business-date", "action=update", "offset=-1", "unit=workday").out())
                .contains("→ 2026-12-18（金）");
        assertThat(tester().run("business-date", "action=update", "offset=7", "unit=workday").out())
                .contains("→ 2027-01-05（火）");
        assertThat(tester().run("business-date", "action=update", "offset=0", "unit=workday").out())
                .contains("→ 2026-12-21（月）");
    }

    @Test
    void 指定の誤りは_8() {
        assertError(tester().run("business-date", "date=2027-01-04"),
                "date は参照（action=show）では指定できません");
        assertError(tester().run("business-date", "action=update", "date=2027-01-04", "offset=1"),
                "date と offset は同時に指定できません");
        assertError(tester().run("business-date", "action=update", "unit=workday"),
                "unit は offset と一緒に指定してください");
        assertError(tester().run("business-date", "action=update", "date=2051-01-04"),
                "date がカレンダーの有効範囲の外です");
        assertError(tester().run("business-date", "action=update", "calendar=jp-standard"),
                "managed の）カレンダーでないので、更新できません");
        assertError(tester().run("business-date", "calendar=no-such"), "no-such");
    }

    private static void assertError(BatchResult result, String message) {
        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains(message);
    }
}
