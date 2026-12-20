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

import cherry.bizcal.Bizcal;
import cherry.etude.app.common.test.PostgresTestSupport;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.application.name=app-common-test")
class MyBatisBusinessDateStoreTest extends PostgresTestSupport {

    @Autowired
    MyBatisBusinessDateStore store;

    @Autowired
    Bizcal bizcal;

    @Test
    void マイグレーションで標準カレンダーの業務日付が入る() {
        // 初期値はマイグレーションを実行した日（日本時間）。日付の境目をまたいだ場合も許す
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Tokyo"));
        assertThat(store.find("etude")).hasValueSatisfying(r -> {
            assertThat(r.businessDate()).isBetween(today.minusDays(1), today);
            assertThat(r.updatedBy()).isEqualTo("flyway");
        });
    }

    @Test
    void 保存した業務日付を読める() {
        BusinessDateRecord saved = store.save("test-save", LocalDate.of(2027, 4, 1), "tester");

        assertThat(store.find("test-save")).hasValueSatisfying(r -> {
            assertThat(r.businessDate()).isEqualTo(LocalDate.of(2027, 4, 1));
            assertThat(r.updatedBy()).isEqualTo("tester");
            assertThat(r.updatedAt().toInstant()).isEqualTo(saved.updatedAt().toInstant()); // 返した値と保存した値が同じ
        });
    }

    @Test
    void 保存し直すと書き換わる() {
        store.save("test-resave", LocalDate.of(2027, 4, 1), "first");
        store.save("test-resave", LocalDate.of(2027, 4, 2), "second");

        assertThat(store.find("test-resave")).hasValueSatisfying(r -> {
            assertThat(r.businessDate()).isEqualTo(LocalDate.of(2027, 4, 2));
            assertThat(r.updatedBy()).isEqualTo("second");
        });
    }

    @Test
    void 保存先の窓口で更新すると更新者はアプリ名() {
        store.setBusinessDate("test-spi", LocalDate.of(2027, 5, 6));

        assertThat(store.getBusinessDate("test-spi")).hasValue(LocalDate.of(2027, 5, 6));
        assertThat(store.find("test-spi")).hasValueSatisfying(r -> assertThat(r.updatedBy()).isEqualTo("app-common-test"));
    }

    @Test
    void ない業務日付は空() {
        assertThat(store.find("no-such-calendar")).isEmpty();
        assertThat(store.getBusinessDate("no-such-calendar")).isEmpty();
    }

    @Test
    void 業務カレンダーは保存先の業務日付を使う() {
        LocalDate original = store.find("etude").orElseThrow().businessDate();
        try {
            store.save("etude", LocalDate.of(2027, 3, 31), "tester");

            assertThat(bizcal.today()).isEqualTo(LocalDate.of(2027, 3, 31));
            assertThat(bizcal.year().getValue()).isEqualTo(2026); // 4 月始まりなので 2027-03-31 は 2026 年度
        } finally {
            store.save("etude", original, "tester");
        }
    }
}
