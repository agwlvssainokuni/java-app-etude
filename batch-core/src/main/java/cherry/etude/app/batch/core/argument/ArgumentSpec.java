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

/**
 * サブコマンドの引数の仕様（不変）。{@link #builder()} で組み立てる。
 *
 * <pre>{@code
 * static final ArgumentSpec SPEC = ArgumentSpec.builder()
 *         .string("file", "入力ファイル")                    // 必須
 *         .string("output", "出力ファイル").optional()       // 任意・省略時は値なし
 *         .integer("times", 1, "回数").min(1).max(10)        // 任意・省略時は 1
 *         .runName("実行識別名").optional()                   // run-name=...（任意）
 *         .build();
 * }</pre>
 */
public final class ArgumentSpec {

    /** 実行識別名の引数名。{@link ArgumentSpecBuilder#runName(String)} で宣言したサブコマンドだけが受け取る。 */
    public static final String RUN_NAME = "run-name";

    private static final ArgumentSpec NONE = new ArgumentSpec(Map.of());

    private final Map<String, Argument<?>> arguments;

    ArgumentSpec(Map<String, Argument<?>> arguments) {
        this.arguments = new LinkedHashMap<>(arguments);
    }

    /**
     * 引数のない仕様を返す。
     *
     * @return 引数のない仕様
     */
    public static ArgumentSpec none() {
        return NONE;
    }

    /**
     * 仕様を組み立てる。
     *
     * @return 組み立て役
     */
    public static ArgumentSpecBuilder builder() {
        return new ArgumentSpecBuilder();
    }

    /**
     * 引数の定義を、宣言した順に返す。
     *
     * @return 引数の定義
     */
    public List<Argument<?>> arguments() {
        return List.copyOf(new ArrayList<>(arguments.values()));
    }

    /**
     * 引数の定義を返す。
     *
     * @param name 引数名
     * @return 引数の定義。なければ空
     */
    public Optional<Argument<?>> argument(String name) {
        return Optional.ofNullable(arguments.get(name));
    }

    /**
     * 実行識別名（{@value #RUN_NAME}）を受け取るかを返す。
     *
     * @return 受け取るなら {@code true}
     */
    public boolean acceptsRunName() {
        return arguments.containsKey(RUN_NAME);
    }

    /**
     * コマンドラインの引数（{@code name=value} の列）を解析する。
     *
     * @param rawArguments コマンドラインの引数
     * @return 解析した引数
     * @throws ArgumentException 引数に誤りがある場合
     */
    public Arguments parse(List<String> rawArguments) throws ArgumentException {
        return ArgumentParser.parse(this, rawArguments);
    }
}
