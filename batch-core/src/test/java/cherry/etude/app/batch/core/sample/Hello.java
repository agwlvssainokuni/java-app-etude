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
import org.springframework.stereotype.Component;

/** 挨拶を出す。{@code times} が 0 なら警告。 */
@Component("Hello")
public class Hello implements BatchCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .string("name", "名前")
            .integer("times", 1, "回数").min(0).max(3)
            .string("token", "秘密の値").optional().sensitive()
            .build();

    @Override
    public String description() {
        return "挨拶を出す";
    }

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) {
        int times = context.arguments().getInteger("times");
        for (int i = 0; i < times; i++) {
            System.out.println("Hello, " + context.arguments().getString("name") + "!");
        }
        return times == 0 ? ExitStatus.WARNING : ExitStatus.NORMAL;
    }
}
