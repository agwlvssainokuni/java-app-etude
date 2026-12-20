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

package cherry.etude.app.batch.core.argument;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** コマンドラインの引数（{@code name=value} の列）の解析。 */
final class ArgumentParser {

    private ArgumentParser() {
    }

    static Arguments parse(ArgumentSpec spec, List<String> rawArguments) throws ArgumentException {
        Map<String, String> displayed = new LinkedHashMap<>();
        Map<String, Object> values = new LinkedHashMap<>();
        for (String raw : rawArguments) {
            parseOne(spec, raw, displayed, values);
        }
        applyDefaults(spec, displayed, values);
        return new Arguments(spec, displayed, values);
    }

    /** 指定された引数（{@code name=value}）を 1 つ解析する。 */
    private static void parseOne(ArgumentSpec spec, String raw, Map<String, String> displayed,
            Map<String, Object> values) throws ArgumentException {
        int eq = raw.indexOf('=');
        if (eq <= 0) {
            throw new ArgumentException("引数は name=value の形で指定してください: " + raw);
        }
        String name = raw.substring(0, eq);
        Argument<?> argument = spec.argument(name)
                .orElseThrow(() -> new ArgumentException("未定義の引数です: " + name));
        if (values.containsKey(name)) {
            throw new ArgumentException("引数が重複しています: " + name);
        }
        String value = raw.substring(eq + 1);
        values.put(name, convert(argument, value));
        displayed.put(name, argument.displayedValue(value));
    }

    /** 省略された引数に省略時の値を入れ、必須の引数の不足を確かめる。 */
    private static void applyDefaults(ArgumentSpec spec, Map<String, String> displayed, Map<String, Object> values)
            throws ArgumentException {
        List<String> missing = new ArrayList<>();
        for (Argument<?> argument : spec.arguments()) {
            if (values.containsKey(argument.name())) {
                continue;
            }
            Object defaultValue = argument.defaultValue();
            if (argument.required()) {
                missing.add(argument.name());
            } else if (defaultValue != null) {
                values.put(argument.name(), defaultValue);
                displayed.put(argument.name(), argument.displayedDefaultValue().orElseThrow());
            }
        }
        if (!missing.isEmpty()) {
            throw new ArgumentException("必須の引数がありません: " + String.join(", ", missing));
        }
    }

    private static <T> T convert(Argument<T> argument, String value) throws ArgumentException {
        String shown = argument.sensitive() ? "（秘密の値のため表示しない）" : ": " + value;
        T converted;
        try {
            converted = argument.type().parse(value);
        } catch (RuntimeException e) {
            throw new ArgumentException("引数 " + argument.name() + " の値を " + argument.type().displayName()
                    + " として解釈できません" + shown, e);
        }
        Optional<ArgumentConstraint<? super T>> violated = argument.violatedConstraint(converted);
        if (violated.isPresent()) {
            throw new ArgumentException("引数 " + argument.name() + " の値が条件（" + violated.get().description()
                    + "）に合いません" + shown);
        }
        return converted;
    }
}
