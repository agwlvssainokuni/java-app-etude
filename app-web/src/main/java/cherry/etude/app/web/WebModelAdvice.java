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

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * すべての画面のモデルに、ログインしている利用者（{@code currentUser}）を入れる。
 */
@ControllerAdvice(basePackages = "cherry.etude.app.web")
public class WebModelAdvice {

    private static final String ROLE_PREFIX = "ROLE_";

    /** 助言役を作る（Spring が呼ぶ）。 */
    public WebModelAdvice() {
    }

    /**
     * ログインしている利用者を返す。
     *
     * @param authentication 認証
     * @return 利用者。ログインしていなければ {@code null}
     */
    @ModelAttribute("currentUser")
    public @Nullable CurrentUser currentUser(@Nullable Authentication authentication) {
        if (authentication == null) {
            return null;
        }
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a != null && a.startsWith(ROLE_PREFIX))
                .map(a -> a.substring(ROLE_PREFIX.length()))
                .toList();
        return new CurrentUser(authentication.getName(), roles, roles.contains("ADMIN"));
    }
}
