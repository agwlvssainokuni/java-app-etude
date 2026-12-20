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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 束縛された機能IDを返す、試験用のハンドラ。 */
@RestController
@FunctionId("func-class")
public class ProbeController {

    @GetMapping("/probe/class")
    String byClass() {
        return ExecutionContext.FUNCTION_ID.orElse("(none)");
    }

    @GetMapping("/probe/method")
    @FunctionId("func-method")
    String byMethod() {
        return ExecutionContext.FUNCTION_ID.orElse("(none)");
    }
}
