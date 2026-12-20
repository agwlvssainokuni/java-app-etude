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

package cherry.etude.app.batch.businesscalendar;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.etude.app.batch.BatchTestSupport;
import cherry.etude.app.batch.core.testing.BatchResult;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.Test;

class BusinessCalendarTest extends BatchTestSupport {

    @Test
    void 省略すると業務日付を含む年度を出す() {
        // 業務日付を 2027-03-31 にすると、今年度は 2026 年度
        tester().run("business-date", "action=update", "date=2027-03-31");

        BatchResult result = tester().run("business-calendar");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out())
                .contains("営業日カレンダー: etude 2026 年度（2026-04-01〜2027-03-31）")
                .contains("2026-04（営業日 21 日）")
                .contains(" 日  月  火  水  木  金  土")
                .contains("[26] 27  28 [29] 30\n")
                .contains("休日: 4/29（水）昭和の日")
                .contains("2027-03（営業日");
    }

    @Test
    void 年度を指定する() {
        BatchResult result = tester().run("business-calendar", "year=2027");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("2027 年度（2027-04-01〜2028-03-31）");
    }

    @Test
    void 有効範囲の外の年度は_8() {
        BatchResult result = tester().run("business-calendar", "year=2051");

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("有効範囲外");
    }

    @Test
    void 機能ID領域のファイルに書き出す() throws IOException {
        BatchResult result = tester()
                .property("app.file-space.spaces.business-calendar", "functions/business-calendar")
                .run("business-calendar", "year=2027", "output=out/fy2027.txt");

        assertThat(result.exitCode()).isZero();
        assertThat(Files.readString(baseDir.resolve("functions/business-calendar/out/fy2027.txt")))
                .startsWith("営業日カレンダー: etude 2027 年度");
    }

    @Test
    void 領域の外へは書き出せない() {
        BatchResult result = tester()
                .property("app.file-space.spaces.business-calendar", "functions/business-calendar")
                .run("business-calendar", "output=../escape.txt");

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(baseDir.resolve("functions/escape.txt")).doesNotExist();
    }
}
