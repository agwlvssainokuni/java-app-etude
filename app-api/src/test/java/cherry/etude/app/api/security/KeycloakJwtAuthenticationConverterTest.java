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

package cherry.etude.app.api.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

class KeycloakJwtAuthenticationConverterTest {

    final KeycloakJwtAuthenticationConverter converter = new KeycloakJwtAuthenticationConverter("etude-api");

    @Test
    void realm_とクライアントのロールを権限にする() {
        Jwt jwt = jwt(Map.of(
                "preferred_username", "admin1",
                "realm_access", Map.of("roles", List.of("USER", "ADMIN")),
                "resource_access", Map.of(
                        "etude-api", Map.of("roles", List.of("API_WRITER")),
                        "other", Map.of("roles", List.of("IGNORED")))));

        AbstractAuthenticationToken token = converter.convert(jwt);

        assertThat(token.getName()).isEqualTo("admin1");
        assertThat(token.getAuthorities()).extracting(GrantedAuthority::getAuthority)
                .containsExactly("ROLE_USER", "ROLE_ADMIN", "ROLE_API_WRITER");
    }

    @Test
    void ロールがなければ権限なしで名前は_sub() {
        AbstractAuthenticationToken token = converter.convert(jwt(Map.of()));

        assertThat(token.getName()).isEqualTo("subject-1");
        assertThat(token.getAuthorities()).isEmpty();
    }

    private static Jwt jwt(Map<String, Object> claims) {
        Jwt.Builder builder = Jwt.withTokenValue("token").header("alg", "none").subject("subject-1")
                .issuedAt(Instant.now()).expiresAt(Instant.now().plusSeconds(60));
        claims.forEach(builder::claim);
        return builder.build();
    }
}
