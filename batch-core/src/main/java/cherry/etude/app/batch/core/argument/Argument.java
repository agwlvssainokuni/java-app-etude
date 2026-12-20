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
import java.util.List;
import java.util.Optional;
import org.jspecify.annotations.Nullable;

/**
 * 引数の定義。型付きの定数として宣言し、{@link ArgumentSpecBuilder#add(Argument)} でまとめることもできる。
 *
 * @param <T>          値の型
 * @param name         引数名
 * @param type         型
 * @param description  説明
 * @param required     必須なら {@code true}
 * @param defaultValue 省略時の値（なければ {@code null}）
 * @param constraints  制約
 * @param sensitive    秘密の値なら {@code true}（ログ・メッセージ・使い方に {@code ***} を出す）
 */
public record Argument<T>(
        String name,
        ArgumentType<T> type,
        String description,
        boolean required,
        @Nullable T defaultValue,
        List<ArgumentConstraint<? super T>> constraints,
        boolean sensitive) {

    /** 秘密の値の代わりに出す文字列。 */
    public static final String MASK = "***";

    /**
     * 制約を変更できない写しにする。
     */
    public Argument {
        constraints = List.copyOf(constraints);
    }

    /**
     * 必須の引数を作る。
     *
     * @param <T>         値の型
     * @param name        引数名
     * @param type        型
     * @param description 説明
     * @return 引数の定義
     */
    public static <T> Argument<T> required(String name, ArgumentType<T> type, String description) {
        return new Argument<>(name, type, description, true, null, List.of(), false);
    }

    /**
     * 任意の引数を作る。
     *
     * @param <T>          値の型
     * @param name         引数名
     * @param type         型
     * @param defaultValue 省略時の値（{@code null} なら省略時は値なし）
     * @param description  説明
     * @return 引数の定義
     */
    public static <T> Argument<T> optional(String name, ArgumentType<T> type, @Nullable T defaultValue,
            String description) {
        return new Argument<>(name, type, description, false, defaultValue, List.of(), false);
    }

    /**
     * 任意（省略時は値なし）にした写しを返す。
     *
     * @return 写し
     */
    public Argument<T> asOptional() {
        return new Argument<>(name, type, description, false, defaultValue, constraints, sensitive);
    }

    /**
     * 秘密の値にした写しを返す。
     *
     * @return 写し
     */
    public Argument<T> asSensitive() {
        return new Argument<>(name, type, description, required, defaultValue, constraints, true);
    }

    /**
     * 制約を加えた写しを返す。
     *
     * @param description 制約の説明
     * @param condition   値が合うときに {@code true} を返す条件
     * @return 写し
     */
    public Argument<T> withConstraint(String description, java.util.function.Predicate<? super T> condition) {
        List<ArgumentConstraint<? super T>> added = new ArrayList<>(constraints);
        added.add(new ArgumentConstraint<>(description, condition));
        return new Argument<>(name, type, this.description, required, defaultValue, added, sensitive);
    }

    /**
     * 値が制約に合うかを確かめる。
     *
     * @param value 値
     * @return 合わない制約。すべて合えば空
     */
    public Optional<ArgumentConstraint<? super T>> violatedConstraint(T value) {
        return constraints.stream().filter(c -> !c.accepts(value)).findFirst();
    }

    /**
     * ログやメッセージに出す形にする（秘密の値なら {@value #MASK}）。
     *
     * @param raw コマンドラインに書かれた値
     * @return 出す値
     */
    public String displayedValue(String raw) {
        return sensitive ? MASK : raw;
    }

    /**
     * 省略時の値を、ログや使い方に出す形で返す。
     *
     * @return 省略時の値。なければ空
     */
    public Optional<String> displayedDefaultValue() {
        T value = defaultValue;
        return value == null ? Optional.empty() : Optional.of(displayedValue(type.format(value)));
    }
}
