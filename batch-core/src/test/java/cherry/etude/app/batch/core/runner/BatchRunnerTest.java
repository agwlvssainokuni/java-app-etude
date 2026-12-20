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

import static org.assertj.core.api.Assertions.assertThat;

import cherry.etude.app.batch.core.sample.SampleApplication;
import cherry.etude.app.batch.core.testing.BatchResult;
import cherry.etude.app.batch.core.testing.BatchTester;
import org.junit.jupiter.api.Test;

class BatchRunnerTest {

    final BatchTester tester = BatchTester.of(SampleApplication.class)
            .property("spring.main.banner-mode", "off");

    @Test
    void 正常に終われば_0() {
        BatchResult result = tester.run("hello", "name=batch", "times=2");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out().replace("\r\n", "\n")).contains("Hello, batch!\nHello, batch!\n"); // Windows の改行は \r\n
        assertThat(result.out()).contains("サブコマンドを開始します: hello {name=batch, times=2}");
        assertThat(result.out()).containsPattern("サブコマンドを終了します: hello NORMAL\\(0\\) \\d+\\.\\d{3}s");
    }

    @Test
    void 警告なら_4() {
        assertThat(tester.run("hello", "name=batch", "times=0").exitCode()).isEqualTo(4);
    }

    @Test
    void 例外なら_8() {
        BatchResult result = tester.run("fail");

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.out()).contains("サブコマンドが失敗しました: fail").contains("失敗の試験");
    }

    @Test
    void サブコマンドがなければ使い方を出して_8() {
        BatchResult result = tester.run();

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("サブコマンドを指定してください。").contains("hello").contains("show-context");
    }

    @Test
    void 不明なサブコマンドは_8() {
        BatchResult result = tester.run("no-such");

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err()).contains("不明なサブコマンドです: no-such");
    }

    @Test
    void 引数の誤りはサブコマンドの使い方を出して_8() {
        BatchResult result = tester.run("hello", "name=batch", "times=9");

        assertThat(result.exitCode()).isEqualTo(8);
        assertThat(result.err())
                .contains("引数 times の値が条件（3 以下）に合いません: 9")
                .contains("name=<文字列>")
                .contains("（省略時: 1、0 以上、3 以下）回数");
    }

    @Test
    void help_は一覧を出して_0() {
        BatchResult result = tester.run("help");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("hello").contains("挨拶を出す").contains("fail").contains("help");
    }

    @Test
    void help_にサブコマンドを付けると引数を出す() {
        BatchResult result = tester.run("help", "hello");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("name=<文字列>").contains("（必須）名前");
    }

    @Test
    void 秘密の値はログに出さない() {
        BatchResult result = tester.run("hello", "name=batch", "token=s3cret");

        assertThat(result.exitCode()).isZero();
        assertThat(result.out()).contains("token=***").doesNotContain("s3cret");
    }

    @Test
    void 機能IDにサブコマンド名を束縛する() {
        BatchResult result = tester.run("show-context");

        assertThat(result.out()).contains("function-id=show-context").contains("run-name=(none)");
    }

    @Test
    void 実行識別名を指定すれば束縛する() {
        BatchResult result = tester.run("show-context", "run-name=run-1");

        assertThat(result.out()).contains("function-id=show-context")
                .contains("run-name=run-1")
                .contains("context.run-name=run-1");
    }

    @Test
    void 実行識別名の形が誤っていれば_8() {
        assertThat(tester.run("show-context", "run-name=../x").exitCode()).isEqualTo(8);
    }
}
