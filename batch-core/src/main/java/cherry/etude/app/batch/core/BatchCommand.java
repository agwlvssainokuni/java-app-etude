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

package cherry.etude.app.batch.core;

import cherry.etude.app.batch.core.argument.ArgumentSpec;

/**
 * バッチ（サブコマンド 1 つ分の処理）。サブコマンド名（kebab-case）を PascalCase にした名前で Bean にする（{@code count-lines} → {@code CountLines}）。
 *
 * <p>実行中は、基盤の機能ID（{@code ExecutionContext.FUNCTION_ID}）にサブコマンド名が束縛されている。
 * 実行識別名を受け取るサブコマンド（{@link cherry.etude.app.batch.core.argument.ArgumentSpecBuilder#runName(String)}）では、
 * 指定があれば {@code ExecutionContext.RUN_NAME} にも束縛されている。ファイル操作は、注入した {@code FileSpaces} から
 * {@code openManager()} で開き、try-with-resources で閉じる。
 */
public interface BatchCommand {

    /**
     * 使い方に出す説明を返す。
     *
     * @return 説明（既定は空）
     */
    default String description() {
        return "";
    }

    /**
     * 引数の仕様を返す。
     *
     * @return 引数の仕様（既定は引数なし）
     */
    default ArgumentSpec argumentSpec() {
        return ArgumentSpec.none();
    }

    /**
     * サブコマンドを実行する。
     *
     * @param context 実行の文脈
     * @return 終了状態
     * @throws Exception 処理に失敗した場合（終了状態は {@link ExitStatus#ERROR} になる）
     */
    ExitStatus execute(CommandContext context) throws Exception;
}
