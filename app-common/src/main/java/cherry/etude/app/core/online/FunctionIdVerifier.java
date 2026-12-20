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

import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * 起動時に、アプリのすべてのハンドラに機能ID（{@link FunctionId}）があることを確かめる。ないハンドラがあれば起動に失敗する。
 * フレームワークのハンドラ（{@code org.springframework} の下。エラーの応答など）は対象外。
 */
public class FunctionIdVerifier implements ApplicationListener<ContextRefreshedEvent> {

    private final List<RequestMappingHandlerMapping> mappings;

    /**
     * 検査役を作る。
     *
     * @param mappings ハンドラの対応表
     */
    public FunctionIdVerifier(List<RequestMappingHandlerMapping> mappings) {
        this.mappings = List.copyOf(mappings);
    }

    @Override
    public void onApplicationEvent(ContextRefreshedEvent event) {
        FunctionIds functionIds = new FunctionIds();
        TreeSet<String> missing = new TreeSet<>();
        for (RequestMappingHandlerMapping mapping : mappings) {
            for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : mapping.getHandlerMethods().entrySet()) {
                HandlerMethod handler = entry.getValue();
                if (!FunctionIds.isFrameworkHandler(handler) && functionIds.of(handler).isEmpty()) {
                    missing.add(handler.getShortLogMessage());
                }
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("機能ID（@FunctionId）のないハンドラがあります: " + missing);
        }
    }
}
