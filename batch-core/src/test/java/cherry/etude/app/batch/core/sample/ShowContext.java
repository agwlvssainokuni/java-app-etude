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

package cherry.etude.app.batch.core.sample;

import cherry.etude.app.batch.core.CommandContext;
import cherry.etude.app.batch.core.ExitStatus;
import cherry.etude.app.batch.core.BatchCommand;
import cherry.etude.app.batch.core.argument.ArgumentSpec;
import cherry.filespace.ExecutionContext;
import org.springframework.stereotype.Component;

/** 束縛された機能IDと実行識別名を出す。 */
@Component("ShowContext")
public class ShowContext implements BatchCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .runName("実行ごとの領域を分ける").optional()
            .build();

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) {
        System.out.println("function-id=" + ExecutionContext.FUNCTION_ID.orElse("(none)"));
        System.out.println("run-name=" + ExecutionContext.RUN_NAME.orElse("(none)"));
        System.out.println("context.run-name=" + context.runName().orElse("(none)"));
        return ExitStatus.NORMAL;
    }
}
