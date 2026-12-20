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

/**
 * 画面に出す、ログインしている利用者。
 *
 * @param name  名前（SAML の NameID）
 * @param roles ロール（{@code ROLE_} を除いた名前）
 * @param admin ロール {@code ADMIN} を持つなら {@code true}
 */
public record CurrentUser(String name, List<String> roles, boolean admin) {
}
