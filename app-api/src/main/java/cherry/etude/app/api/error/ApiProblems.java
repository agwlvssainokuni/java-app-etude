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

package cherry.etude.app.api.error;

import cherry.bizval.Violation;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

/**
 * 入力のエラーと業務チェックのエラーの応答（Problem Details、RFC 9457）。どちらも違反の一覧を {@code violations}
 * （ルールの ID・項目・メッセージ）に入れる。
 */
public final class ApiProblems {

    private ApiProblems() {
    }

    /**
     * 単項目チェックのエラー（400）。
     *
     * @param ruleId  ルールの ID
     * @param field   項目
     * @param message メッセージ
     * @return 応答
     */
    public static ProblemDetail invalidInput(String ruleId, String field, String message) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "入力にエラーがあります");
        problem.setTitle("入力のエラー");
        problem.setProperty("violations",
                List.of(Map.<String, Object>of("ruleId", ruleId, "fields", List.of(field), "message", message)));
        return problem;
    }

    /**
     * 業務チェックのエラー（422）。エラーの違反だけを入れる。
     *
     * @param violations 違反
     * @return 応答
     */
    public static ProblemDetail rejected(List<Violation> violations) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, "業務チェックのエラーがあります");
        problem.setTitle("業務チェックのエラー");
        problem.setProperty("violations", violations.stream()
                .filter(Violation::isError)
                .map(v -> Map.<String, Object>of("ruleId", v.ruleId(), "fields", v.fields(), "message", v.message()))
                .toList());
        return problem;
    }
}
