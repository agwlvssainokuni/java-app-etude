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

package cherry.etude.app.common.validation;

import cherry.bizval.Violation;
import java.io.Serial;
import java.util.List;

/**
 * 業務チェック（java-business-validator）のエラー。画面はエラーを表示し、API は Problem Details（RFC 9457）で返す。
 */
public class BusinessValidationException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    @SuppressWarnings("serial") // 違反の一覧は直列化しない前提（例外を直列化して受け渡さない）
    private final List<Violation> violations;

    /**
     * 例外を作る。
     *
     * @param violations 違反（エラーを 1 つ以上含む）
     */
    public BusinessValidationException(List<Violation> violations) {
        super("業務チェックのエラー: " + violations.stream().map(Violation::message).toList());
        this.violations = List.copyOf(violations);
    }

    /**
     * 違反を返す。
     *
     * @return 違反
     */
    public List<Violation> violations() {
        return violations;
    }

    /**
     * 違反にエラーがあれば例外を投げる。
     *
     * @param violations 違反
     * @throws BusinessValidationException エラーがある場合
     */
    public static void throwIfErrors(List<Violation> violations) {
        if (Violation.hasErrors(violations)) {
            throw new BusinessValidationException(violations);
        }
    }
}
