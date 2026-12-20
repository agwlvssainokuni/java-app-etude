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

import cherry.filespace.ExecutionContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.assertj.MockMvcTester;

@WebMvcTest(ProbeController.class)
@ImportAutoConfiguration(FunctionIdAutoConfiguration.class)
class FunctionIdHandlerAdapterTest {

    @Autowired
    MockMvcTester mvc;

    @Test
    void クラスの機能IDを束縛する() {
        assertThat(mvc.get().uri("/probe/class")).hasStatusOk().hasBodyTextEqualTo("func-class");
    }

    @Test
    void メソッドの機能IDがクラスのものより優先する() {
        assertThat(mvc.get().uri("/probe/method")).hasStatusOk().hasBodyTextEqualTo("func-method");
    }

    @Test
    void ハンドラの外では束縛しない() {
        assertThat(ExecutionContext.FUNCTION_ID.isBound()).isFalse();
    }
}
