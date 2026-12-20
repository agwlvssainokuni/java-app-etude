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

import cherry.etude.app.batch.core.ExitStatus;
import cherry.etude.app.batch.core.BatchCommand;
import cherry.etude.app.batch.core.argument.ArgumentException;
import cherry.etude.app.batch.core.argument.Arguments;
import cherry.filespace.ExecutionContext;
import java.io.PrintStream;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;

/**
 * サブコマンドを実行する。コマンドラインの {@code --} で始まらない引数のうち、先頭がサブコマンド名、残りがその引数。
 *
 * <ol>
 *   <li>サブコマンドを探し、引数を解析する（誤りは使い方を出して 8）</li>
 *   <li>機能ID（= サブコマンド名）と、実行識別名（受け取る場合の {@code run-name=...}）を束縛して実行する</li>
 *   <li>開始と終了（終了状態・終了コード・経過時間）を記録する</li>
 * </ol>
 */
public class BatchRunner implements ApplicationRunner, ExitCodeGenerator {

    private static final Logger log = LoggerFactory.getLogger(BatchRunner.class);

    private final BatchCommandRegistry registry;
    private final Duration gracePeriod;
    private ExitStatus exitStatus = ExitStatus.ERROR;

    BatchRunner(BatchCommandRegistry registry, Duration gracePeriod) {
        this.registry = registry;
        this.gracePeriod = gracePeriod;
    }

    @Override
    public void run(ApplicationArguments args) {
        exitStatus = execute(args.getNonOptionArgs());
    }

    @Override
    public int getExitCode() {
        return exitStatus.code();
    }

    private ExitStatus execute(List<String> nonOptionArgs) {
        if (nonOptionArgs.isEmpty()) {
            return usageError("サブコマンドを指定してください。");
        }
        String name = nonOptionArgs.getFirst();
        List<String> rest = nonOptionArgs.subList(1, nonOptionArgs.size());
        if (BatchCommandRegistry.HELP.equals(name)) {
            return help(rest);
        }
        Optional<BatchCommand> found = registry.find(name);
        if (found.isEmpty()) {
            return usageError("不明なサブコマンドです: " + name);
        }
        BatchCommand command = found.get();
        Arguments arguments;
        try {
            arguments = command.argumentSpec().parse(rest);
        } catch (ArgumentException e) {
            PrintStream err = System.err;
            err.println(e.getMessage());
            new UsagePrinter(err).print(name, command);
            return ExitStatus.ERROR;
        }
        return runSubcommand(name, command, arguments);
    }

    private ExitStatus runSubcommand(String name, BatchCommand command, Arguments arguments) {
        log.info("サブコマンドを開始します: {} {}", name, arguments.asMap());
        long started = System.nanoTime();
        Cancellation cancellation = new Cancellation(Thread.currentThread());
        ShutdownGuard guard = ShutdownGuard.install(name, cancellation, gracePeriod);
        ExitStatus status = ExitStatus.ERROR;
        try {
            status = invoke(name, command, arguments, cancellation);
            log.info("サブコマンドを終了します: {} {}({}) {}", name, status, status.code(), elapsed(started));
        } finally {
            // Error で抜けたときも、終わったことを知らせてフックを外す（外さないと、JVM の終了時にフックが待ってしまう）
            cancellation.finish(status);
            guard.uninstall();
        }
        return status;
    }

    private static ExitStatus invoke(String name, BatchCommand command, Arguments arguments, Cancellation cancellation) {
        ExitStatus status;
        try {
            status = bind(name, arguments).call(
                    () -> command.execute(new DefaultCommandContext(name, arguments, cancellation)));
        } catch (Exception e) {
            if (cancellation.isRequested()) {
                log.warn("サブコマンドが中断で例外を投げました: {}", name, e);
            } else {
                log.error("サブコマンドが失敗しました: {}", name, e);
            }
            status = ExitStatus.ERROR;
        }
        if (cancellation.isRequested()) {
            log.warn("サブコマンドが中断されました: {}", name);
            status = ExitStatus.ERROR;
        }
        return status;
    }

    /** 機能ID（= サブコマンド名）と、指定があれば実行識別名を束縛する。 */
    private static ScopedValue.Carrier bind(String name, Arguments arguments) {
        ScopedValue.Carrier carrier = ScopedValue.where(ExecutionContext.FUNCTION_ID, name);
        Optional<String> runName = arguments.runName();
        if (runName.isPresent()) {
            carrier = carrier.where(ExecutionContext.RUN_NAME, runName.get());
        }
        return carrier;
    }

    private static String elapsed(long started) {
        return String.format(Locale.ROOT, "%.3fs", (System.nanoTime() - started) / 1_000_000_000.0);
    }

    private ExitStatus help(List<String> targets) {
        if (targets.isEmpty()) {
            new UsagePrinter(System.out).printAll(registry.all());
            return ExitStatus.NORMAL;
        }
        if (targets.size() > 1) {
            return usageError("help に指定できるサブコマンドは 1 つです: " + String.join(" ", targets));
        }
        String target = targets.getFirst();
        if (BatchCommandRegistry.HELP.equals(target)) {
            new UsagePrinter(System.out).printAll(registry.all());
            return ExitStatus.NORMAL;
        }
        Optional<BatchCommand> found = registry.find(target);
        if (found.isEmpty()) {
            return usageError("不明なサブコマンドです: " + target);
        }
        new UsagePrinter(System.out).print(target, found.get());
        return ExitStatus.NORMAL;
    }

    private ExitStatus usageError(String message) {
        PrintStream err = System.err;
        err.println(message);
        new UsagePrinter(err).printAll(registry.all());
        return ExitStatus.ERROR;
    }
}
