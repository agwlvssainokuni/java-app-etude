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

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.saml2.provider.service.authentication.OpenSaml5AuthenticationProvider;
import org.springframework.security.web.SecurityFilterChain;

/**
 * 画面の認証。Keycloak と SAML で連携する（SP の設定と IdP のメタデータは application.yml）。
 *
 * <ul>
 *   <li>ログイン：未認証の利用者を Keycloak へ送り、戻ってきた assertion で認証する。ロールは属性 {@code Role} から読む</li>
 *   <li>ログアウト：{@code POST /logout} で、Keycloak とのシングルログアウトをしてから {@code /logged-out} へ</li>
 *   <li>SP のメタデータ：{@code /saml2/metadata/keycloak}</li>
 * </ul>
 *
 * <p>画面ごとのロールは {@code @PreAuthorize} で指定する。
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfiguration {

    /** 設定を作る（Spring が呼ぶ）。 */
    public SecurityConfiguration() {
    }

    /**
     * 画面の認証の設定。
     *
     * @param http 設定の組み立て役
     * @return 設定
     * @throws Exception 組み立てに失敗した場合
     */
    @Bean
    public SecurityFilterChain webSecurityFilterChain(HttpSecurity http) throws Exception {
        OpenSaml5AuthenticationProvider provider = new OpenSaml5AuthenticationProvider();
        provider.setResponseAuthenticationConverter(new SamlRoleAuthenticationConverter());
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/css/**", "/logged-out", "/error").permitAll()
                        .anyRequest().authenticated())
                .saml2Login(saml2 -> saml2.authenticationManager(new ProviderManager(provider)))
                .saml2Logout(withDefaults())
                .saml2Metadata(withDefaults())
                .logout(logout -> logout.logoutSuccessUrl("/logged-out"));
        return http.build();
    }
}
