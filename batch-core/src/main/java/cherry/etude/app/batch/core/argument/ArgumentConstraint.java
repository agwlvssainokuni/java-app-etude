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

import java.util.function.Predicate;

/**
 * 引数の値の制約。合わない値は引数の誤り（終了コード 8）になり、使い方に説明が出る。
 *
 * @param <T>         値の型
 * @param description 説明（使い方とエラーのメッセージに出す）
 * @param condition   値が合うときに {@code true} を返す条件
 */
public record ArgumentConstraint<T>(String description, Predicate<? super T> condition) {

    /**
     * 値が制約に合うかを返す。
     *
     * @param value 値
     * @return 合えば {@code true}
     */
    public boolean accepts(T value) {
        return condition.test(value);
    }
}
