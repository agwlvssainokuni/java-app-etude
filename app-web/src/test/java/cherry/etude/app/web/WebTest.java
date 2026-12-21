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

package cherry.etude.app.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static cherry.etude.app.web.SamlTestAuthentications.saml;

import cherry.etude.app.common.businessdate.MyBatisBusinessDateStore;
import cherry.etude.app.core.test.PostgresTestSupport;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestSamlConfiguration.class)
class WebTest extends PostgresTestSupport {

    @Autowired
    MockMvcTester mvc;

    @Autowired
    MyBatisBusinessDateStore store;

    @Value("${app.file-space.base-directory}")
    Path baseDir;

    @BeforeEach
    void 業務日付を_2026_12_18_にしておく() {
        store.save("etude", LocalDate.of(2026, 12, 18), "test");
    }

    static RequestPostProcessor user() {
        return saml("user1", "USER");
    }

    static RequestPostProcessor admin() {
        return saml("admin1", "USER", "ADMIN");
    }

    @Test
    void ログインしていなければ_Keycloak_へ送る() {
        assertThat(mvc.get().uri("/")).hasStatus3xxRedirection()
                .redirectedUrl().contains("/saml2/authenticate");
    }

    @Test
    void トップ画面に業務日付を出す() {
        assertThat(mvc.get().uri("/").with(user())).hasStatusOk()
                .bodyText().contains("2026-12-18（金）").contains("営業日").contains("2026 年度")
                .doesNotContain("業務日付の変更");
    }

    @Test
    void 管理者には業務日付の変更の入口を出す() {
        assertThat(mvc.get().uri("/").with(admin())).hasStatusOk().bodyText().contains("業務日付の変更");
    }

    @Test
    void 営業日カレンダーを出す() {
        assertThat(mvc.get().uri("/business-calendar?year=2027").with(user())).hasStatusOk()
                .bodyText().contains("2027 年度").contains("2027-04-01 〜 2028-03-31").contains("4/29（木）昭和の日");
    }

    @Test
    void 業務日付の変更はロール_ADMIN_だけ() {
        assertThat(mvc.get().uri("/business-date").with(user())).hasStatus(403);
        assertThat(mvc.get().uri("/business-date").with(admin())).hasStatusOk();
    }

    @Test
    void 業務日付を変更する() {
        assertThat(mvc.post().uri("/business-date").with(admin()).with(csrf()).param("date", "2027-01-04"))
                .hasStatus3xxRedirection().hasRedirectedUrl("/");
        assertThat(store.find("etude")).hasValueSatisfying(r -> {
            assertThat(r.businessDate()).isEqualTo(LocalDate.of(2027, 1, 4));
            assertThat(r.updatedBy()).isEqualTo("web/admin1");
        });
    }

    @Test
    void 業務チェックのエラーを画面に出す() {
        assertThat(mvc.post().uri("/business-date").with(admin()).with(csrf()).param("date", "2051-01-04"))
                .hasStatusOk().bodyText().contains("業務日付がカレンダーの有効範囲の外です");
    }

    @Test
    void 日付がなければ画面にエラーを出す() {
        assertThat(mvc.post().uri("/business-date").with(admin()).with(csrf()))
                .hasStatusOk().bodyText().contains("業務日付を指定してください");
    }

    @Test
    void CSRF_トークンがなければ変更できない() {
        assertThat(mvc.post().uri("/business-date").with(admin()).param("date", "2027-01-04")).hasStatus(403);
    }

    @Test
    void ファイルをアップロードしてダウンロードする() throws IOException {
        MockMultipartFile file = new MockMultipartFile("file", "売上.csv", "text/csv",
                "a,b\n1,2\n".getBytes(StandardCharsets.UTF_8));

        assertThat(mvc.post().uri("/files").multipart().file(file).with(user()).with(csrf()))
                .hasStatus3xxRedirection().flash().containsEntry("message", "受け取りました: 売上.csv");
        assertThat(Files.readString(baseDir.resolve("functions/web-files/uploads/売上.csv"))).isEqualTo("a,b\n1,2\n");
        assertThat(mvc.get().uri("/files").with(user())).hasStatusOk().bodyText().contains("売上.csv");
        assertThat(mvc.get().uri("/files/download").param("name", "売上.csv").with(user()))
                .hasStatusOk().hasBodyTextEqualTo("a,b\n1,2\n");
    }

    @Test
    void 受け付けない拡張子と領域の外の名前は拒む() {
        MockMultipartFile exe = new MockMultipartFile("file", "a.exe", "application/octet-stream", new byte[] {1});
        assertThat(mvc.post().uri("/files").multipart().file(exe).with(user()).with(csrf()))
                .flash().containsKey("error");

        MockMultipartFile escape = new MockMultipartFile("file", "../escape.csv", "text/csv", new byte[] {1});
        assertThat(mvc.post().uri("/files").multipart().file(escape).with(user()).with(csrf()))
                .flash().containsEntry("error", "ファイル名が正しくありません: ../escape.csv");
        assertThat(baseDir.resolve("functions/web-files/escape.csv")).doesNotExist();

        assertThat(mvc.get().uri("/files/download").param("name", "../../x").with(user())).hasStatus(404);
    }

    @Test
    void ログアウトの後の画面はログインしなくても見られる() {
        assertThat(mvc.get().uri("/logged-out")).hasStatusOk().bodyText().contains("ログアウトしました");
    }

    @Test
    void SP_のメタデータを返す() {
        assertThat(mvc.get().uri("/saml2/metadata/keycloak")).hasStatusOk()
                .bodyText().contains("saml2/service-provider-metadata/keycloak");
    }
}
