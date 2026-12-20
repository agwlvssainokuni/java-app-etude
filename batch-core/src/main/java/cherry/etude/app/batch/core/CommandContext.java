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

import cherry.etude.app.batch.core.argument.Arguments;
import java.util.Optional;

/**
 * サブコマンドの実行の文脈。
 */
public interface CommandContext {

    /**
     * サブコマンド名（kebab-case）を返す。機能IDと同じ。
     *
     * @return サブコマンド名
     */
    String name();

    /**
     * 解析した引数を返す。
     *
     * @return 引数
     */
    Arguments arguments();

    /**
     * 実行識別名を返す。{@code arguments().runName()} と同じ。
     *
     * @return 実行識別名。受け取らない、または省略した場合は空
     */
    default Optional<String> runName() {
        return arguments().runName();
    }

    /**
     * 中断（Ctrl+C・SIGTERM）が要求されたかを返す。長い処理は、区切りごとに確かめて早めに終える。
     * 中断が要求されると、実行しているスレッドにも割り込みがかかる。
     *
     * @return 中断が要求されたら {@code true}
     */
    boolean isCancelled();
}
