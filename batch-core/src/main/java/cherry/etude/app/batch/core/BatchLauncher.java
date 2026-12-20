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

package cherry.etude.app.batch.core;

import java.util.Map;
import org.springframework.boot.SpringApplication;

/**
 * バッチのアプリを起動する入口。{@code @SpringBootApplication} のクラスの {@code main} から呼ぶ。
 *
 * <pre>{@code
 * public static void main(String[] args) {
 *     System.exit(BatchLauncher.run(MyBatchApplication.class, args));
 * }
 * }</pre>
 */
public final class BatchLauncher {

    private BatchLauncher() {
    }

    /**
     * アプリを起動し、サブコマンドを実行する。
     *
     * @param source 構成クラス
     * @param args   コマンドラインの引数
     * @return 終了コード。起動に失敗したときは {@link ExitStatus#ERROR} の値
     */
    public static int run(Class<?> source, String... args) {
        return run(new Class<?>[] {source}, args);
    }

    /**
     * アプリを起動し、サブコマンドを実行する。
     *
     * @param sources 構成クラス
     * @param args    コマンドラインの引数
     * @return 終了コード。起動に失敗したときは {@link ExitStatus#ERROR} の値
     */
    public static int run(Class<?>[] sources, String... args) {
        try {
            SpringApplication application = new SpringApplication(sources);
            // 中断（Ctrl+C・SIGTERM）は仕組みが扱う。Spring の終了の処理が実行中のサブコマンドと並行に走らないよう、
            // Spring のシャットダウンフックは登録しない。ログを止めるフックも登録しない（中断のログを最後まで出すため）
            application.setRegisterShutdownHook(false);
            application.setDefaultProperties(Map.of("logging.register-shutdown-hook", "false"));
            return SpringApplication.exit(application.run(args));
        } catch (RuntimeException e) {
            // 起動の失敗は Spring Boot が記録する
            return ExitStatus.ERROR.code();
        }
    }
}
