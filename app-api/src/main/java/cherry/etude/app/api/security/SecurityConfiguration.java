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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * API の認可。Keycloak が発行した OIDC のアクセストークン（JWT）を検証する（発行者と aud は application.yml）。
 * 状態は持たない。エンドポイントごとのロールは {@code @PreAuthorize} で指定する。
 */
@Configuration(proxyBeanMethods = false)
@EnableMethodSecurity
public class SecurityConfiguration {

    /** 設定を作る（Spring が呼ぶ）。 */
    public SecurityConfiguration() {
    }

    /**
     * API の認可の設定。
     *
     * @param http     設定の組み立て役
     * @param clientId API のクライアントID（{@code app.api.client-id}）
     * @return 設定
     * @throws Exception 組み立てに失敗した場合
     */
    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http,
            @Value("${app.api.client-id}") String clientId) throws Exception {
        http.authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/error").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(new KeycloakJwtAuthenticationConverter(clientId))))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // トークンで認可し、クッキーを使わないので、CSRF の対策は要らない
                .csrf(csrf -> csrf.disable());
        return http.build();
    }
}
