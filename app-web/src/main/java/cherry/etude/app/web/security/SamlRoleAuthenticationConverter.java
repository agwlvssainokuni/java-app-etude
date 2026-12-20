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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseAuthenticationConverter;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider.ResponseToken;
import org.springframework.security.saml2.provider.service.authentication.Saml2AssertionAuthentication;
import org.springframework.security.saml2.provider.service.authentication.Saml2Authentication;

/**
 * SAML の assertion の属性 {@code Role}（Keycloak の realm のロール）を、Spring Security の権限（{@code ROLE_} を付けた名前）に変える。
 * Spring Security の既定の変換（{@link ResponseAuthenticationConverter}）で認証を作ってから、ロールの権限を加える。
 */
public class SamlRoleAuthenticationConverter implements Converter<ResponseToken, AbstractAuthenticationToken> {

    /** ロールを入れる属性の名前（compose/keycloak の realm の SAML クライアントの mapper と合わせる）。 */
    public static final String ROLE_ATTRIBUTE = "Role";

    private static final String ROLE_PREFIX = "ROLE_";

    private final ResponseAuthenticationConverter delegate = new ResponseAuthenticationConverter();

    /** 変換役を作る。 */
    public SamlRoleAuthenticationConverter() {
    }

    @Override
    public AbstractAuthenticationToken convert(ResponseToken token) {
        return withRoles(delegate.convert(token));
    }

    /**
     * 認証に、属性 {@value #ROLE_ATTRIBUTE} のロールの権限を加える。
     *
     * @param authentication 既定の変換で作った認証
     * @return ロールの権限を加えた認証
     */
    static AbstractAuthenticationToken withRoles(Saml2Authentication authentication) {
        if (!(authentication instanceof Saml2AssertionAuthentication assertion)) {
            return authentication;
        }
        Set<GrantedAuthority> authorities = new LinkedHashSet<>(assertion.getAuthorities());
        List<Object> roles = assertion.getCredentials().getAttribute(ROLE_ATTRIBUTE);
        if (roles != null) {
            roles.stream().map(String::valueOf).map(r -> new SimpleGrantedAuthority(ROLE_PREFIX + r))
                    .forEach(authorities::add);
        }
        return new Saml2AssertionAuthentication(assertion.getPrincipal(), assertion.getCredentials(), authorities,
                assertion.getRelyingPartyRegistrationId());
    }
}
