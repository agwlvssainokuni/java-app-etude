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
import org.springframework.stereotype.Component;

/** 必ず例外を投げる。 */
@Component("Fail")
public class Fail implements BatchCommand {

    @Override
    public ExitStatus execute(CommandContext context) {
        throw new IllegalStateException("失敗の試験");
    }
}
