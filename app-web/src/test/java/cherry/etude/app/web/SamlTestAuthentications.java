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

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;

import java.io.Serial;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.Saml2AssertionAuthentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2ResponseAssertionAccessor;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

/** 試験で、SAML でログインした状態を作る。 */
public final class SamlTestAuthentications {

    private SamlTestAuthentications() {
    }

    /**
     * SAML でログインした状態にする。
     *
     * @param name  名前（NameID）
     * @param roles ロール（{@code ROLE_} を除いた名前）
     * @return リクエストの後処理
     */
    public static RequestPostProcessor saml(String name, String... roles) {
        List<SimpleGrantedAuthority> authorities = Arrays.stream(roles)
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r)).toList();
        return authentication(new Saml2AssertionAuthentication(name, new Accessor(name), authorities, "keycloak"));
    }

    /** 試験用の assertion の中身。 */
    record Accessor(String nameId) implements Saml2ResponseAssertionAccessor {

        @Serial
        private static final long serialVersionUID = 1L;

        @Override
        public String getNameId() {
            return nameId;
        }

        @Override
        public List<String> getSessionIndexes() {
            return List.of();
        }

        @Override
        public Map<String, List<Object>> getAttributes() {
            return Map.of();
        }

        @Override
        public String getResponseValue() {
            return "";
        }
    }
}
