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

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jspecify.annotations.Nullable;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Keycloak のアクセストークンのロールを、Spring Security の権限（{@code ROLE_} を付けた名前）に変える。
 *
 * <ul>
 *   <li>realm のロール：{@code realm_access.roles}</li>
 *   <li>API のクライアントのロール：{@code resource_access.<クライアントID>.roles}</li>
 * </ul>
 *
 * <p>認証の名前は {@code preferred_username}（なければ {@code sub}、どちらもなければ {@code unknown}）。
 */
public class KeycloakJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private static final String ROLE_PREFIX = "ROLE_";

    private final String clientId;

    /**
     * 変換役を作る。
     *
     * @param clientId API のクライアントID（{@code resource_access} のキー）
     */
    public KeycloakJwtAuthenticationConverter(String clientId) {
        this.clientId = clientId;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Set<GrantedAuthority> authorities = new LinkedHashSet<>();
        roles(jwt.getClaimAsMap("realm_access")).forEach(r -> authorities.add(authority(r)));
        Map<String, Object> resourceAccess = jwt.getClaimAsMap("resource_access");
        if (resourceAccess != null && resourceAccess.get(clientId) instanceof Map<?, ?> client) {
            roles(client).forEach(r -> authorities.add(authority(r)));
        }
        return new JwtAuthenticationToken(jwt, authorities, name(jwt));
    }

    /** 認証の名前：{@code preferred_username}、なければ {@code sub}、どちらもなければ {@code unknown}。 */
    private static String name(Jwt jwt) {
        String name = jwt.getClaimAsString("preferred_username");
        if (name != null) {
            return name;
        }
        String subject = jwt.getSubject();
        return subject != null ? subject : "unknown";
    }

    private static Collection<String> roles(@Nullable Map<?, ?> access) {
        if (access == null || !(access.get("roles") instanceof List<?> roles)) {
            return List.of();
        }
        return roles.stream().filter(String.class::isInstance).map(String.class::cast).toList();
    }

    private static GrantedAuthority authority(String role) {
        return new SimpleGrantedAuthority(ROLE_PREFIX + role);
    }
}
