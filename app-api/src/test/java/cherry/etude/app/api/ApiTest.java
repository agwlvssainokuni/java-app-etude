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

package cherry.etude.app.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import cherry.etude.app.common.businessdate.MyBatisBusinessDateStore;
import cherry.etude.app.core.test.PostgresTestSupport;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.JwtRequestPostProcessor;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@SpringBootTest
@AutoConfigureMockMvc
class ApiTest extends PostgresTestSupport {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    MyBatisBusinessDateStore store;

    @BeforeEach
    void 業務日付を_2026_12_18_にしておく() {
        store.save("etude", LocalDate.of(2026, 12, 18), "test");
    }

    // jwt() は権限を直接与え、KeycloakJwtAuthenticationConverter を通らない（名前は sub になる）。
    // ロールの変換は KeycloakJwtAuthenticationConverterTest で確かめる。
    static JwtRequestPostProcessor user() {
        return jwt().jwt(j -> j.subject("user1"))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    static JwtRequestPostProcessor admin() {
        return jwt().jwt(j -> j.subject("admin1"))
                .authorities(new SimpleGrantedAuthority("ROLE_USER"), new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Test
    void トークンがなければ_401() {
        assertThat(mvc.get().uri("/api/business-date")).hasStatus(401);
    }

    @Test
    void ロールがなければ_403() {
        assertThat(mvc.get().uri("/api/business-date").with(jwt())).hasStatus(403);
    }

    @Test
    void 業務日付を返す() {
        assertThat(mvc.get().uri("/api/business-date").with(user()))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        {"calendarId": "etude", "businessDate": "2026-12-18", "workday": true,
                         "yearMonth": "2026-12", "year": 2026, "managed": true, "updatedBy": "test"}
                        """);
    }

    @Test
    void 業務日付を_DB_で管理しないカレンダーは更新日時と更新者が_null() {
        assertThat(mvc.get().uri("/api/business-date?calendar=jp-standard").with(user()))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("""
                        {"calendarId": "jp-standard", "managed": false, "updatedAt": null, "updatedBy": null}
                        """);
    }

    @Test
    void ないカレンダーは_404() {
        assertThat(mvc.get().uri("/api/business-date?calendar=no-such").with(user())).hasStatus(404);
    }

    @Test
    void 更新はロール_ADMIN_だけ() {
        assertThat(mvc.put().uri("/api/business-date").with(user())
                .contentType(MediaType.APPLICATION_JSON).content("{\"date\": \"2027-01-04\"}"))
                .hasStatus(403);
    }

    @Test
    void 業務日付を更新する() {
        assertThat(mvc.put().uri("/api/business-date").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content("{\"date\": \"2027-01-04\"}"))
                .hasStatusOk()
                .bodyJson().isLenientlyEqualTo("{\"businessDate\": \"2027-01-04\", \"updatedBy\": \"api/admin1\"}");
        assertThat(store.find("etude")).hasValueSatisfying(r -> assertThat(r.updatedBy()).isEqualTo("api/admin1"));
    }

    @Test
    void 業務チェックのエラーは_422_の_Problem_Details() {
        assertThat(mvc.put().uri("/api/business-date").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content("{\"calendar\": \"jp-standard\", \"date\": \"2051-01-04\"}"))
                .hasStatus(422)
                .bodyJson().isLenientlyEqualTo("""
                        {"title": "業務チェックのエラー", "status": 422, "violations": [
                          {"ruleId": "calendar.managed", "fields": ["calendar"]}
                        ]}
                        """);
    }

    @Test
    void ないカレンダーの更新は業務チェックのエラー() {
        assertThat(mvc.put().uri("/api/business-date").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content("{\"calendar\": \"no-such\", \"date\": \"2027-01-04\"}"))
                .hasStatus(422)
                .bodyJson().isLenientlyEqualTo("""
                        {"violations": [{"ruleId": "calendar.exists", "message": "カレンダーがありません"}]}
                        """);
    }

    @Test
    void 日付がなければ_400_の_Problem_Details() {
        assertThat(mvc.put().uri("/api/business-date").with(admin())
                .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .hasStatus(400)
                .bodyJson().isLenientlyEqualTo("""
                        {"title": "入力のエラー", "status": 400, "violations": [{"ruleId": "date.required", "fields": ["date"]}]}
                        """);
    }

    @Test
    void 営業日カレンダーを返す() {
        assertThat(mvc.get().uri("/api/business-calendar?year=2027").with(user()))
                .hasStatusOk()
                .bodyJson().satisfies(json -> {
                    assertThat(json).extractingPath("$.from").isEqualTo("2027-04-01");
                    assertThat(json).extractingPath("$.to").isEqualTo("2028-03-31");
                    assertThat(json).extractingPath("$.days.length()").isEqualTo(366);
                    assertThat(json).extractingPath("$.days[28].holiday").isEqualTo("昭和の日");
                    assertThat(json).extractingPath("$.days[28].workday").isEqualTo(false);
                });
    }
}
