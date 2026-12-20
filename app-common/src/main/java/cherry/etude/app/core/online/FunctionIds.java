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

package cherry.etude.app.core.online;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;

/** ハンドラの機能ID（{@link FunctionId}）を求める。メソッドの注釈を優先し、なければクラスの注釈を使う。 */
final class FunctionIds {

    private final Map<Method, Optional<String>> cache = new ConcurrentHashMap<>();

    Optional<String> of(HandlerMethod handler) {
        return cache.computeIfAbsent(handler.getMethod(), method -> resolve(handler));
    }

    private static Optional<String> resolve(HandlerMethod handler) {
        FunctionId onMethod = AnnotatedElementUtils.findMergedAnnotation(handler.getMethod(), FunctionId.class);
        if (onMethod != null) {
            return Optional.of(onMethod.value());
        }
        FunctionId onType = AnnotatedElementUtils.findMergedAnnotation(handler.getBeanType(), FunctionId.class);
        return Optional.ofNullable(onType).map(FunctionId::value);
    }

    /** フレームワークのハンドラ（エラーの応答など）か。機能IDの注釈を求めない。 */
    static boolean isFrameworkHandler(HandlerMethod handler) {
        return handler.getBeanType().getName().startsWith("org.springframework.");
    }
}
