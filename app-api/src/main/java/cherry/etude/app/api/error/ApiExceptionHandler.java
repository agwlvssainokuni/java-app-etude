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

import cherry.bizcal.BizcalException;
import cherry.bizcal.CalendarNotFoundException;
import cherry.bizval.Violation;
import cherry.etude.app.common.validation.BusinessValidationException;
import cherry.filespace.InvalidSpacePathException;
import cherry.filespace.SpaceAccessDeniedException;
import cherry.filespace.SpaceException;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 例外を Problem Details（RFC 9457）の応答に変える。
 *
 * <ul>
 *   <li>業務チェックのエラー：422。違反の一覧を {@code violations}（ルールの ID・項目・メッセージ）に入れる</li>
 *   <li>業務カレンダー：カレンダーがなければ 404、それ以外（有効範囲の外など）は 422</li>
 *   <li>ファイル領域：パスの誤りは 400、権限の違反は 403、それ以外は 500</li>
 * </ul>
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    /** 例外の変換役を作る（Spring が呼ぶ）。 */
    public ApiExceptionHandler() {
    }

    /**
     * 業務チェックのエラー。
     *
     * @param e 例外
     * @return 応答
     */
    @ExceptionHandler
    public ProblemDetail handle(BusinessValidationException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_CONTENT, "業務チェックのエラーがあります");
        problem.setTitle("業務チェックのエラー");
        List<Map<String, Object>> violations = e.violations().stream()
                .filter(Violation::isError)
                .map(v -> Map.<String, Object>of("ruleId", v.ruleId(), "fields", v.fields(), "message", v.message()))
                .toList();
        problem.setProperty("violations", violations);
        return problem;
    }

    /**
     * 業務カレンダーの例外。
     *
     * @param e 例外
     * @return 応答
     */
    @ExceptionHandler
    public ProblemDetail handle(BizcalException e) {
        HttpStatus status = e instanceof CalendarNotFoundException ? HttpStatus.NOT_FOUND : HttpStatus.UNPROCESSABLE_CONTENT;
        return ProblemDetail.forStatusAndDetail(status, e.getMessage());
    }

    /**
     * ファイル領域の例外。
     *
     * @param e 例外
     * @return 応答
     */
    @ExceptionHandler
    public ProblemDetail handle(SpaceException e) {
        HttpStatus status = switch (e) {
            case InvalidSpacePathException ignored -> HttpStatus.BAD_REQUEST;
            case SpaceAccessDeniedException ignored -> HttpStatus.FORBIDDEN;
            default -> HttpStatus.INTERNAL_SERVER_ERROR;
        };
        return ProblemDetail.forStatusAndDetail(status, status == HttpStatus.INTERNAL_SERVER_ERROR
                ? "ファイルの操作に失敗しました" : e.getMessage());
    }
}
