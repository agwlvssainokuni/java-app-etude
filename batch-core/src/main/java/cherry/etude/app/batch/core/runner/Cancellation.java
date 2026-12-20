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
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.jspecify.annotations.Nullable;

/** 中断の要求と、サブコマンドの終わりを、実行のスレッドとシャットダウンのスレッドの間で受け渡す。 */
final class Cancellation {

    private final Thread worker;
    private final CountDownLatch finished = new CountDownLatch(1);
    private boolean requested;
    private @Nullable ExitStatus status;

    Cancellation(Thread worker) {
        this.worker = worker;
    }

    /** 中断を要求する。すでに終わっていれば、その終了状態を返す（要求はしない）。 */
    synchronized Optional<ExitStatus> request() {
        if (status != null) {
            return Optional.of(status);
        }
        requested = true;
        worker.interrupt();
        return Optional.empty();
    }

    synchronized boolean isRequested() {
        return requested;
    }

    synchronized void finish(ExitStatus exitStatus) {
        status = exitStatus;
        finished.countDown();
    }

    boolean awaitFinish(Duration timeout) throws InterruptedException {
        return finished.await(timeout.toNanos(), TimeUnit.NANOSECONDS);
    }
}
