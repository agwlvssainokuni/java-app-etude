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

package cherry.etude.app.common.businessdate;

import cherry.bizval.Violation;
import java.util.List;

/**
 * 業務日付の更新の結果。業務チェックのエラーは例外にせず {@link Rejected} で返す（呼び出し元は switch で受け分ける）。
 */
public sealed interface UpdateBusinessDateResult {

    /**
     * 更新した。
     *
     * @param record 保存した行
     */
    record Updated(BusinessDateRecord record) implements UpdateBusinessDateResult {
    }

    /**
     * 業務チェックのエラーで更新しなかった。
     *
     * @param violations 違反（エラーを 1 つ以上含む。警告も含む）
     */
    record Rejected(List<Violation> violations) implements UpdateBusinessDateResult {
    }
}
