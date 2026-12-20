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

package cherry.etude.app.batch.core.runner;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * コマンド名（kebab-case）と Bean 名（PascalCase）の対応。
 */
public final class BatchCommandNames {

    private static final Pattern KEBAB_CASE = Pattern.compile("[a-z][a-z0-9]*(?:-[a-z0-9]+)*");
    private static final Pattern PASCAL_CASE = Pattern.compile("(?:[A-Z][a-z0-9]*)+");

    private BatchCommandNames() {
    }

    /**
     * コマンド名を Bean 名にする（{@code count-lines} → {@code CountLines}）。
     *
     * @param command コマンド名
     * @return Bean 名。コマンド名の形（kebab-case）でなければ空
     */
    public static Optional<String> toBeanName(String command) {
        if (!KEBAB_CASE.matcher(command).matches()) {
            return Optional.empty();
        }
        StringBuilder sb = new StringBuilder(command.length());
        for (String word : command.split("-", -1)) {
            sb.append(Character.toUpperCase(word.charAt(0))).append(word, 1, word.length());
        }
        return Optional.of(sb.toString());
    }

    /**
     * Bean 名をコマンド名にする（{@code CountLines} → {@code count-lines}）。
     *
     * @param beanName Bean 名
     * @return コマンド名。往復で同じ Bean 名に戻らなければ空
     */
    public static Optional<String> toCommand(String beanName) {
        if (!PASCAL_CASE.matcher(beanName).matches()) {
            return Optional.empty();
        }
        StringBuilder sb = new StringBuilder(beanName.length() + 4);
        for (int i = 0; i < beanName.length(); i++) {
            char c = beanName.charAt(i);
            if (i > 0 && Character.isUpperCase(c)) {
                sb.append('-');
            }
            sb.append(c);
        }
        String command = sb.toString().toLowerCase(Locale.ROOT);
        return toBeanName(command).filter(beanName::equals).map(ignored -> command);
    }
}
