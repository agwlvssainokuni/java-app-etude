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

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import org.jspecify.annotations.Nullable;

/**
 * 引数の仕様の組み立て役。
 *
 * <p>型名のメソッドは、省略時の値を渡さなければ必須、渡せば任意。直後の {@link #optional()}・{@link #sensitive()}・
 * 制約（{@link #min(long)}・{@link #max(long)}・{@link #matches(String)}）は、直前に加えた引数に効く。
 */
public final class ArgumentSpecBuilder {

    private static final Pattern RUN_NAME_PATTERN = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_-]*");

    private final Map<String, Argument<?>> arguments = new LinkedHashMap<>();
    private @Nullable String last;
    private boolean addingRunName;

    ArgumentSpecBuilder() {
    }

    /**
     * 引数の定義を加える。
     *
     * @param argument 引数の定義
     * @return この組み立て役
     * @throws IllegalArgumentException 同じ名前の引数が既にある場合、{@value ArgumentSpec#RUN_NAME} を
     *     {@link #runName(String)} 以外で加えた場合
     */
    public ArgumentSpecBuilder add(Argument<?> argument) {
        if (arguments.containsKey(argument.name())) {
            throw new IllegalArgumentException("引数が重複しています: " + argument.name());
        }
        if (argument.name().equals(ArgumentSpec.RUN_NAME) && !addingRunName) {
            throw new IllegalArgumentException(
                    ArgumentSpec.RUN_NAME + " は実行識別名のために予約しています。runName(...) で宣言してください");
        }
        arguments.put(argument.name(), argument);
        last = argument.name();
        return this;
    }

    /**
     * 必須の文字列の引数を加える。
     *
     * @param name        引数名
     * @param description 説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder string(String name, String description) {
        return add(Argument.required(name, ArgumentType.STRING, description));
    }

    /**
     * 任意の文字列の引数を加える。
     *
     * @param name         引数名
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder string(String name, String defaultValue, String description) {
        return add(Argument.optional(name, ArgumentType.STRING, defaultValue, description));
    }

    /**
     * 必須の整数（{@code int}）の引数を加える。
     *
     * @param name        引数名
     * @param description 説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder integer(String name, String description) {
        return add(Argument.required(name, ArgumentType.INTEGER, description));
    }

    /**
     * 任意の整数（{@code int}）の引数を加える。
     *
     * @param name         引数名
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder integer(String name, int defaultValue, String description) {
        return add(Argument.optional(name, ArgumentType.INTEGER, defaultValue, description));
    }

    /**
     * 必須の整数（{@code long}）の引数を加える。
     *
     * @param name        引数名
     * @param description 説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder longValue(String name, String description) {
        return add(Argument.required(name, ArgumentType.LONG, description));
    }

    /**
     * 任意の整数（{@code long}）の引数を加える。
     *
     * @param name         引数名
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder longValue(String name, long defaultValue, String description) {
        return add(Argument.optional(name, ArgumentType.LONG, defaultValue, description));
    }

    /**
     * 任意の真偽値の引数を加える。
     *
     * @param name         引数名
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder bool(String name, boolean defaultValue, String description) {
        return add(Argument.optional(name, ArgumentType.BOOLEAN, defaultValue, description));
    }

    /**
     * 必須の日付の引数を加える。
     *
     * @param name        引数名
     * @param description 説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder date(String name, String description) {
        return add(Argument.required(name, ArgumentType.DATE, description));
    }

    /**
     * 任意の日付の引数を加える。
     *
     * @param name         引数名
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder date(String name, LocalDate defaultValue, String description) {
        return add(Argument.optional(name, ArgumentType.DATE, defaultValue, description));
    }

    /**
     * 必須の列挙型の引数を加える。
     *
     * @param <E>         列挙型
     * @param name        引数名
     * @param type        列挙型のクラス
     * @param description 説明
     * @return この組み立て役
     */
    public <E extends Enum<E>> ArgumentSpecBuilder enumeration(String name, Class<E> type, String description) {
        return add(Argument.required(name, ArgumentType.enumOf(type), description));
    }

    /**
     * 任意の列挙型の引数を加える。
     *
     * @param <E>          列挙型
     * @param name         引数名
     * @param type         列挙型のクラス
     * @param defaultValue 省略時の値
     * @param description  説明
     * @return この組み立て役
     */
    public <E extends Enum<E>> ArgumentSpecBuilder enumeration(String name, Class<E> type, E defaultValue,
            String description) {
        return add(Argument.optional(name, ArgumentType.enumOf(type), defaultValue, description));
    }

    /**
     * 実行識別名（{@code run-name=...}）を、必須の引数として受け取ると宣言する。任意にするには直後に {@link #optional()} を付ける。
     * 値は実行中、基盤の {@code ExecutionContext.RUN_NAME} に束縛する。
     *
     * @param description 説明
     * @return この組み立て役
     */
    public ArgumentSpecBuilder runName(String description) {
        addingRunName = true;
        try {
            return add(Argument.required(ArgumentSpec.RUN_NAME, ArgumentType.STRING, description)
                    .withConstraint("英数字・_・- で、英数字で始まる", v -> RUN_NAME_PATTERN.matcher(v).matches()));
        } finally {
            addingRunName = false;
        }
    }

    /**
     * 直前の引数を、任意（省略時の値がなければ値なし）にする。
     *
     * @return この組み立て役
     */
    public ArgumentSpecBuilder optional() {
        return modifyLast(Argument::asOptional);
    }

    /**
     * 直前の引数を、秘密の値にする（ログ・メッセージ・使い方に {@value Argument#MASK} を出す）。
     *
     * @return この組み立て役
     */
    public ArgumentSpecBuilder sensitive() {
        return modifyLast(Argument::asSensitive);
    }

    /**
     * 直前の整数の引数に、下限を付ける。
     *
     * @param minimum 下限（含む）
     * @return この組み立て役
     * @throws IllegalStateException 直前の引数が整数でない場合
     */
    public ArgumentSpecBuilder min(long minimum) {
        return modifyLast(a -> withNumberConstraint(a, minimum + " 以上", v -> v >= minimum));
    }

    /**
     * 直前の整数の引数に、上限を付ける。
     *
     * @param maximum 上限（含む）
     * @return この組み立て役
     * @throws IllegalStateException 直前の引数が整数でない場合
     */
    public ArgumentSpecBuilder max(long maximum) {
        return modifyLast(a -> withNumberConstraint(a, maximum + " 以下", v -> v <= maximum));
    }

    /**
     * 直前の文字列の引数に、形（正規表現。値の全体が一致）を付ける。
     *
     * @param regex 正規表現
     * @return この組み立て役
     * @throws IllegalStateException 直前の引数が文字列でない場合
     */
    public ArgumentSpecBuilder matches(String regex) {
        Pattern pattern = Pattern.compile(regex);
        return modifyLast(a -> {
            if (!a.type().equals(ArgumentType.STRING)) {
                throw new IllegalStateException("matches は文字列の引数にだけ付けられます: " + a.name());
            }
            @SuppressWarnings("unchecked") // 型を確かめた
            Argument<String> s = (Argument<String>) a;
            return s.withConstraint("形が " + regex, v -> pattern.matcher(v).matches());
        });
    }

    /**
     * 仕様を作る。
     *
     * @return 仕様
     * @throws IllegalStateException 省略時の値が制約に合わない引数がある場合
     */
    public ArgumentSpec build() {
        for (Argument<?> argument : arguments.values()) {
            checkDefault(argument);
        }
        return new ArgumentSpec(arguments);
    }

    private ArgumentSpecBuilder modifyLast(UnaryOperator<Argument<?>> modifier) {
        String name = last;
        if (name == null) {
            throw new IllegalStateException("先に引数を加えてください");
        }
        Argument<?> current = arguments.get(name);
        if (current == null) {
            throw new IllegalStateException("先に引数を加えてください");
        }
        arguments.put(name, modifier.apply(current));
        return this;
    }

    private static Argument<?> withNumberConstraint(Argument<?> argument, String description,
            java.util.function.LongPredicate condition) {
        if (argument.type().equals(ArgumentType.INTEGER)) {
            @SuppressWarnings("unchecked") // 型を確かめた
            Argument<Integer> i = (Argument<Integer>) argument;
            return i.withConstraint(description, v -> condition.test(v));
        }
        if (argument.type().equals(ArgumentType.LONG)) {
            @SuppressWarnings("unchecked") // 型を確かめた
            Argument<Long> l = (Argument<Long>) argument;
            return l.withConstraint(description, v -> condition.test(v));
        }
        throw new IllegalStateException("min・max は整数の引数にだけ付けられます: " + argument.name());
    }

    private static <T> void checkDefault(Argument<T> argument) {
        T value = argument.defaultValue();
        if (value == null) {
            return;
        }
        Optional<ArgumentConstraint<? super T>> violated = argument.violatedConstraint(value);
        if (violated.isPresent()) {
            throw new IllegalStateException("引数 " + argument.name() + " の省略時の値が条件（"
                    + violated.get().description() + "）に合いません");
        }
    }
}
