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
import java.util.Arrays;
import java.util.Locale;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 引数の型。文字列の値を変換する関数と、使い方に出す名前を持つ。
 *
 * <p>同じ Java の型の {@code ArgumentType} は等しいとみなす（{@link #enumOf(Class)} を何度呼んでも同じ型になる）。
 *
 * @param <T> 変換した値の型
 */
public final class ArgumentType<T> {

    /** 文字列（そのまま）。 */
    public static final ArgumentType<String> STRING = new ArgumentType<>("文字列", String.class, s -> s, s -> s);

    /** 整数（{@code int}）。 */
    public static final ArgumentType<Integer> INTEGER =
            new ArgumentType<>("整数", Integer.class, Integer::valueOf, String::valueOf);

    /** 整数（{@code long}）。 */
    public static final ArgumentType<Long> LONG = new ArgumentType<>("整数", Long.class, Long::valueOf, String::valueOf);

    /** 真偽値（{@code true} または {@code false}）。 */
    public static final ArgumentType<Boolean> BOOLEAN =
            new ArgumentType<>("true|false", Boolean.class, ArgumentType::parseBoolean, String::valueOf);

    /** 日付（{@code yyyy-MM-dd}）。 */
    public static final ArgumentType<LocalDate> DATE =
            new ArgumentType<>("yyyy-MM-dd", LocalDate.class, LocalDate::parse, LocalDate::toString);

    private final String displayName;
    private final Class<T> javaType;
    private final Function<String, T> parser;
    private final Function<T, String> formatter;

    private ArgumentType(String displayName, Class<T> javaType, Function<String, T> parser,
            Function<T, String> formatter) {
        this.displayName = displayName;
        this.javaType = javaType;
        this.parser = parser;
        this.formatter = formatter;
    }

    /**
     * 列挙型の引数の型を作る。コマンドラインでは定数名を小文字の kebab-case で書く（{@code DRY_RUN} → {@code dry-run}）。
     *
     * @param <E>  列挙型
     * @param type 列挙型のクラス
     * @return 引数の型
     */
    public static <E extends Enum<E>> ArgumentType<E> enumOf(Class<E> type) {
        String names = Arrays.stream(type.getEnumConstants())
                .map(ArgumentType::formatEnum)
                .collect(Collectors.joining("|"));
        return new ArgumentType<>(names, type,
                s -> Enum.valueOf(type, s.toUpperCase(Locale.ROOT).replace('-', '_')),
                ArgumentType::formatEnum);
    }

    /**
     * 使い方に出す名前を返す。
     *
     * @return 名前
     */
    public String displayName() {
        return displayName;
    }

    /**
     * 変換した値の Java の型を返す。
     *
     * @return Java の型
     */
    public Class<T> javaType() {
        return javaType;
    }

    /**
     * 文字列の値を変換する。
     *
     * @param value 文字列の値
     * @return 変換した値
     * @throws RuntimeException 変換できない場合
     */
    public T parse(String value) {
        return parser.apply(value);
    }

    /**
     * 値を、コマンドラインに書く形の文字列にする。
     *
     * @param value 値
     * @return 文字列
     */
    public String format(T value) {
        return formatter.apply(value);
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof ArgumentType<?> other && javaType.equals(other.javaType);
    }

    @Override
    public int hashCode() {
        return javaType.hashCode();
    }

    @Override
    public String toString() {
        return displayName;
    }

    private static Boolean parseBoolean(String value) {
        return switch (value) {
            case "true" -> Boolean.TRUE;
            case "false" -> Boolean.FALSE;
            default -> throw new IllegalArgumentException("true か false で指定してください");
        };
    }

    private static String formatEnum(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
