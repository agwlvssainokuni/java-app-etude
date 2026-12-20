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

package cherry.etude.app.web.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.Saml2AssertionAuthentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2ResponseAssertionAccessor;

class SamlRoleAuthenticationConverterTest {

    @Test
    void 属性_Role_のロールを権限に加える() {
        Saml2AssertionAuthentication authentication = new Saml2AssertionAuthentication("admin1",
                accessor(Map.of("Role", List.of("USER", "ADMIN"), "email", List.of("a@example.com"))),
                List.of(new SimpleGrantedAuthority("FACTOR_SAML_RESPONSE")), "keycloak");

        AbstractAuthenticationToken converted = SamlRoleAuthenticationConverter.withRoles(authentication);

        assertThat(converted.getName()).isEqualTo("admin1");
        assertThat(converted.isAuthenticated()).isTrue();
        assertThat(converted.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("FACTOR_SAML_RESPONSE", "ROLE_USER", "ROLE_ADMIN");
    }

    @Test
    void 属性_Role_がなければ権限はそのまま() {
        Saml2AssertionAuthentication authentication = new Saml2AssertionAuthentication("user1",
                accessor(Map.of()), List.of(), "keycloak");

        assertThat(SamlRoleAuthenticationConverter.withRoles(authentication).getAuthorities()).isEmpty();
    }

    private static Saml2ResponseAssertionAccessor accessor(Map<String, List<Object>> attributes) {
        return new Saml2ResponseAssertionAccessor() {
            private static final long serialVersionUID = 1L;

            @Override
            public String getNameId() {
                return "name-id";
            }

            @Override
            public List<String> getSessionIndexes() {
                return List.of();
            }

            @Override
            public Map<String, List<Object>> getAttributes() {
                return attributes;
            }

            @Override
            public String getResponseValue() {
                return "";
            }
        };
    }
}
