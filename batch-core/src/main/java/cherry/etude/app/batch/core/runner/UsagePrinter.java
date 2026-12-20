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
import cherry.etude.app.batch.core.argument.Argument;
import cherry.etude.app.batch.core.argument.ArgumentConstraint;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

/** 使い方を出す。 */
final class UsagePrinter {

    private final PrintStream out;

    UsagePrinter(PrintStream out) {
        this.out = out;
    }

    void printAll(Map<String, BatchCommand> commands) {
        out.println("使い方: java -jar <jar> [--spring.prop=value ...] <subcommand> [name=value ...]");
        out.println("サブコマンド:");
        commands.forEach((sub, command) -> out.printf("  %-20s %s%n", sub, command.description()));
        out.printf("  %-20s %s%n", BatchCommandRegistry.HELP, "使い方を出す（help <subcommand> で、サブコマンドの引数）");
    }

    void print(String name, BatchCommand command) {
        out.println("使い方: java -jar <jar> [--spring.prop=value ...] " + name + " [name=value ...]");
        if (!command.description().isEmpty()) {
            out.println("  " + command.description());
        }
        List<Argument<?>> arguments = command.argumentSpec().arguments();
        if (arguments.isEmpty()) {
            out.println("引数: なし");
            return;
        }
        out.println("引数:");
        for (Argument<?> argument : arguments) {
            StringBuilder note = new StringBuilder(argument.required() ? "必須"
                    : argument.displayedDefaultValue().map(value -> "省略時: " + value).orElse("任意"));
            for (ArgumentConstraint<?> constraint : argument.constraints()) {
                note.append('、').append(constraint.description());
            }
            out.printf("  %-24s （%s）%s%n", argument.name() + "=<" + argument.type().displayName() + ">", note,
                    argument.description());
        }
    }
}
