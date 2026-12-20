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

/**
 * 解析した引数。値は、定義した型の取り出しのメソッドで、名前を指定して取り出す。
 *
 * <p>定義と違う型で取り出す、または定義していない名前を指定すると {@link IllegalArgumentException}（プログラムの誤り）。
 * 値のない引数を {@code get...} で取り出すと {@link IllegalStateException}（任意の引数は {@code find...} で取り出す）。
 */
public final class Arguments {

    private final ArgumentSpec spec;
    private final Map<String, String> displayed;
    private final Map<String, Object> values;

    Arguments(ArgumentSpec spec, Map<String, String> displayed, Map<String, Object> values) {
        this.spec = spec;
        this.displayed = new LinkedHashMap<>(displayed);
        this.values = new LinkedHashMap<>(values);
    }

    /**
     * 値を取り出す。
     *
     * @param <T>  値の型
     * @param name 引数名
     * @param type 型
     * @return 値。なければ空
     */
    public <T> Optional<T> find(String name, ArgumentType<T> type) {
        Argument<?> argument = spec.argument(name)
                .orElseThrow(() -> new IllegalArgumentException("未定義の引数です: " + name));
        if (!argument.type().equals(type)) {
            throw new IllegalArgumentException(
                    "引数 " + name + " の型は " + argument.type().javaType().getSimpleName() + " です");
        }
        return Optional.ofNullable(values.get(name)).map(type.javaType()::cast);
    }

    /**
     * 値を取り出す。
     *
     * @param <T>  値の型
     * @param name 引数名
     * @param type 型
     * @return 値
     * @throws IllegalStateException 値がない場合
     */
    public <T> T get(String name, ArgumentType<T> type) {
        return find(name, type).orElseThrow(() -> new IllegalStateException("引数 " + name + " の値がありません"));
    }

    /**
     * 型付きの定義で値を取り出す。
     *
     * @param <T>      値の型
     * @param argument 引数の定義
     * @return 値。なければ空
     */
    public <T> Optional<T> find(Argument<T> argument) {
        return find(argument.name(), argument.type());
    }

    /**
     * 型付きの定義で値を取り出す。
     *
     * @param <T>      値の型
     * @param argument 引数の定義
     * @return 値
     * @throws IllegalStateException 値がない場合
     */
    public <T> T get(Argument<T> argument) {
        return get(argument.name(), argument.type());
    }

    /**
     * 文字列の値を取り出す。
     *
     * @param name 引数名
     * @return 値
     */
    public String getString(String name) {
        return get(name, ArgumentType.STRING);
    }

    /**
     * 文字列の値を取り出す。
     *
     * @param name 引数名
     * @return 値。なければ空
     */
    public Optional<String> findString(String name) {
        return find(name, ArgumentType.STRING);
    }

    /**
     * 整数（{@code int}）の値を取り出す。
     *
     * @param name 引数名
     * @return 値
     */
    public int getInteger(String name) {
        return get(name, ArgumentType.INTEGER);
    }

    /**
     * 整数（{@code int}）の値を取り出す。
     *
     * @param name 引数名
     * @return 値。なければ空
     */
    public Optional<Integer> findInteger(String name) {
        return find(name, ArgumentType.INTEGER);
    }

    /**
     * 整数（{@code long}）の値を取り出す。
     *
     * @param name 引数名
     * @return 値
     */
    public long getLong(String name) {
        return get(name, ArgumentType.LONG);
    }

    /**
     * 整数（{@code long}）の値を取り出す。
     *
     * @param name 引数名
     * @return 値。なければ空
     */
    public Optional<Long> findLong(String name) {
        return find(name, ArgumentType.LONG);
    }

    /**
     * 真偽値を取り出す。
     *
     * @param name 引数名
     * @return 値
     */
    public boolean getBoolean(String name) {
        return get(name, ArgumentType.BOOLEAN);
    }

    /**
     * 日付の値を取り出す。
     *
     * @param name 引数名
     * @return 値
     */
    public LocalDate getDate(String name) {
        return get(name, ArgumentType.DATE);
    }

    /**
     * 日付の値を取り出す。
     *
     * @param name 引数名
     * @return 値。なければ空
     */
    public Optional<LocalDate> findDate(String name) {
        return find(name, ArgumentType.DATE);
    }

    /**
     * 列挙型の値を取り出す。
     *
     * @param <E>  列挙型
     * @param name 引数名
     * @param type 列挙型のクラス
     * @return 値
     */
    public <E extends Enum<E>> E getEnum(String name, Class<E> type) {
        return get(name, ArgumentType.enumOf(type));
    }

    /**
     * 列挙型の値を取り出す。
     *
     * @param <E>  列挙型
     * @param name 引数名
     * @param type 列挙型のクラス
     * @return 値。なければ空
     */
    public <E extends Enum<E>> Optional<E> findEnum(String name, Class<E> type) {
        return find(name, ArgumentType.enumOf(type));
    }

    /**
     * 実行識別名（{@value ArgumentSpec#RUN_NAME}）を返す。
     *
     * @return 実行識別名。受け取らない、または省略した場合は空
     */
    public Optional<String> runName() {
        return spec.acceptsRunName() ? findString(ArgumentSpec.RUN_NAME) : Optional.empty();
    }

    /**
     * 引数を、ログに出す形で返す（秘密の値は {@value Argument#MASK}。省略時の値を使った引数も含む）。
     *
     * @return 引数名 → 値（指定した順、続いて省略時の値を使った順）
     */
    public Map<String, String> asMap() {
        return new LinkedHashMap<>(displayed);
    }
}
