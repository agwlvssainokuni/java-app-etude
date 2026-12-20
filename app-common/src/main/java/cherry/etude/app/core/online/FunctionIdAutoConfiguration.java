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
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.webmvc.autoconfigure.WebMvcRegistrations;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerAdapter;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * 画面・API の機能IDの束縛の自動構成。Spring MVC の HandlerAdapter を {@link FunctionIdHandlerAdapter} に差し替え、
 * 起動時に {@link FunctionIdVerifier} で注釈の漏れを確かめる。
 */
@AutoConfiguration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@ConditionalOnClass(RequestMappingHandlerAdapter.class)
public class FunctionIdAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public FunctionIdAutoConfiguration() {
    }

    /**
     * Spring MVC の HandlerAdapter を差し替える。
     *
     * @return 差し替えの登録
     */
    @Bean
    public WebMvcRegistrations functionIdWebMvcRegistrations() {
        return new WebMvcRegistrations() {
            @Override
            public RequestMappingHandlerAdapter getRequestMappingHandlerAdapter() {
                return new FunctionIdHandlerAdapter();
            }
        };
    }

    /**
     * 注釈の漏れの検査。
     *
     * @param mappings ハンドラの対応表
     * @return 検査役
     */
    @Bean
    public FunctionIdVerifier functionIdVerifier(List<RequestMappingHandlerMapping> mappings) {
        return new FunctionIdVerifier(mappings);
    }
}
