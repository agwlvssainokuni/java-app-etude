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

import cherry.filespace.ExecutionContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;

/**
 * ハンドラを呼ぶ間、そのハンドラの機能ID（{@link FunctionId}）を基盤の {@code ExecutionContext.FUNCTION_ID} に束縛する。
 *
 * <p>Servlet Filter の段階ではハンドラが決まっていないので、ハンドラを呼ぶこの部分で束縛する。
 * 束縛の範囲は、引数の解決・メソッドの実行・戻り値の書き出し。機能IDのないハンドラは束縛せずに呼ぶ。
 */
public class FunctionIdHandlerAdapter extends RequestMappingHandlerAdapter {

    private final FunctionIds functionIds = new FunctionIds();

    /** アダプタを作る。 */
    public FunctionIdHandlerAdapter() {
    }

    @Override
    protected @Nullable ModelAndView invokeHandlerMethod(HttpServletRequest request, HttpServletResponse response,
            HandlerMethod handlerMethod) throws Exception {
        Optional<String> functionId = functionIds.of(handlerMethod);
        if (functionId.isEmpty()) {
            return super.invokeHandlerMethod(request, response, handlerMethod);
        }
        return ScopedValue.where(ExecutionContext.FUNCTION_ID, functionId.get())
                .call(() -> super.invokeHandlerMethod(request, response, handlerMethod));
    }
}
