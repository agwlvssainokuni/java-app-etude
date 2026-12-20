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

package cherry.etude.app.batch;

import cherry.etude.app.batch.core.BatchLauncher;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * バッチのアプリの起動クラス。
 */
@SpringBootApplication
public class BatchApplication {

    /** Spring が作る。 */
    public BatchApplication() {
    }

    /**
     * バッチを起動し、終了コードで JVM を終える。
     *
     * @param args コマンドラインの引数（{@code [--spring.prop=value ...] <subcommand> [name=value ...]}）
     */
    public static void main(String[] args) {
        System.exit(BatchLauncher.run(BatchApplication.class, args));
    }
}
