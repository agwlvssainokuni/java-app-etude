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

package cherry.etude.app.batch.core.runner;

import cherry.etude.app.batch.core.BatchCommand;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;
import org.springframework.beans.factory.ListableBeanFactory;

/** サブコマンドの Bean を、サブコマンド名で探す。 */
final class BatchCommandRegistry {

    /** 組み込みの使い方のサブコマンド名（予約した名前）。 */
    static final String HELP = "help";

    private final ListableBeanFactory beanFactory;

    BatchCommandRegistry(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    Optional<BatchCommand> find(String name) {
        if (HELP.equals(name)) {
            return Optional.empty();
        }
        return BatchCommandNames.toBeanName(name)
                .filter(bean -> beanFactory.containsBean(bean) && beanFactory.isTypeMatch(bean, BatchCommand.class))
                .map(bean -> beanFactory.getBean(bean, BatchCommand.class));
    }

    SortedMap<String, BatchCommand> all() {
        SortedMap<String, BatchCommand> commands = new TreeMap<>();
        for (String bean : beanFactory.getBeanNamesForType(BatchCommand.class)) {
            BatchCommandNames.toSubcommand(bean)
                    .filter(sub -> !HELP.equals(sub))
                    .ifPresent(sub -> commands.put(sub, beanFactory.getBean(bean, BatchCommand.class)));
        }
        return commands;
    }
}
