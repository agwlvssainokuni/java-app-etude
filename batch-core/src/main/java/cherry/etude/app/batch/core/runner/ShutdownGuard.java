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
import java.time.Duration;
import java.util.Optional;
import java.util.function.IntConsumer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 中断（Ctrl+C・SIGTERM）を受け取るシャットダウンフック。サブコマンドに中断を知らせ、終わるのを待って（上限あり）、
 * 終了コード 8 で JVM を止める。
 */
final class ShutdownGuard {

    private static final Logger log = LoggerFactory.getLogger(BatchRunner.class);

    private final String name;
    private final Cancellation cancellation;
    private final Duration gracePeriod;
    private final IntConsumer halt;
    private final Thread hook;

    ShutdownGuard(String name, Cancellation cancellation, Duration gracePeriod, IntConsumer halt) {
        this.name = name;
        this.cancellation = cancellation;
        this.gracePeriod = gracePeriod;
        this.halt = halt;
        this.hook = new Thread(this::onShutdown, "batch-shutdown");
    }

    static ShutdownGuard install(String name, Cancellation cancellation, Duration gracePeriod) {
        ShutdownGuard guard = new ShutdownGuard(name, cancellation, gracePeriod, Runtime.getRuntime()::halt);
        Runtime.getRuntime().addShutdownHook(guard.hook);
        return guard;
    }

    void uninstall() {
        if (cancellation.isRequested()) {
            return;
        }
        try {
            Runtime.getRuntime().removeShutdownHook(hook);
        } catch (IllegalStateException e) {
            // 終わった直後にシャットダウンが始まった。フックが、この終了状態で JVM を止める
        }
    }

    void onShutdown() {
        Optional<ExitStatus> finished = cancellation.request();
        if (finished.isPresent()) {
            // 中断より先にサブコマンドが終わっていた
            halt.accept(finished.get().code());
            return;
        }
        log.warn("中断を受け取りました。サブコマンドが終わるのを待ちます（上限 {}）: {}", gracePeriod, name);
        try {
            if (!cancellation.awaitFinish(gracePeriod)) {
                log.error("サブコマンドが {} 以内に終わらなかったので、打ち切ります: {}", gracePeriod, name);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        halt.accept(ExitStatus.ERROR.code());
    }
}
