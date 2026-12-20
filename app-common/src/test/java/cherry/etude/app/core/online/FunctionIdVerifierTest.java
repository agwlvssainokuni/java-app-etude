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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.http.converter.autoconfigure.HttpMessageConvertersAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.webmvc.autoconfigure.DispatcherServletAutoConfiguration;
import org.springframework.boot.webmvc.autoconfigure.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

class FunctionIdVerifierTest {

    final WebApplicationContextRunner runner = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(
                    DispatcherServletAutoConfiguration.class,
                    HttpMessageConvertersAutoConfiguration.class,
                    WebMvcAutoConfiguration.class,
                    FunctionIdAutoConfiguration.class));

    @Test
    void 機能IDのないハンドラがあれば起動に失敗する() {
        runner.withUserConfiguration(NoFunctionIdConfig.class)
                .run(context -> assertThat(context).getFailure()
                        .hasMessageContaining("機能ID（@FunctionId）のないハンドラがあります")
                        .hasMessageContaining("NoFunctionIdController"));
    }

    @Test
    void すべてのハンドラに機能IDがあれば起動する() {
        runner.withUserConfiguration(WithFunctionIdConfig.class)
                .run(context -> assertThat(context).hasNotFailed());
    }

    static class NoFunctionIdConfig {

        @Bean
        NoFunctionIdController noFunctionIdController() {
            return new NoFunctionIdController();
        }
    }

    static class WithFunctionIdConfig {

        @Bean
        ProbeController probeController() {
            return new ProbeController();
        }
    }

    @RestController
    static class NoFunctionIdController {

        @GetMapping("/no-function-id")
        String get() {
            return "x";
        }
    }
}
