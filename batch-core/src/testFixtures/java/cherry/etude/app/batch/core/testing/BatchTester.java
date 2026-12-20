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

package cherry.etude.app.batch.core.testing;

import cherry.etude.app.batch.core.BatchLauncher;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

/**
 * バッチのアプリを実際に起動して、終了コードと、その実行の標準出力・標準エラー（ログを含む）を取る試験の道具。
 *
 * <pre>{@code
 * BatchResult result = BatchTester.of(MyBatchApplication.class)
 *         .property("app.file-space.base-directory", baseDir.toString())
 *         .run("hello", "name=world");
 * }</pre>
 *
 * <p>標準出力・標準エラーを差し替えるので、同時に 1 つだけ実行する（内部で排他する）。
 */
public final class BatchTester {

    private final Class<?>[] sources;
    private final List<String> properties;

    private BatchTester(Class<?>[] sources, List<String> properties) {
        this.sources = sources.clone();
        this.properties = List.copyOf(properties);
    }

    /**
     * 道具を作る。
     *
     * @param sources 構成クラス
     * @return 道具
     */
    public static BatchTester of(Class<?>... sources) {
        if (sources.length == 0) {
            throw new IllegalArgumentException("構成クラスを 1 つ以上指定してください");
        }
        return new BatchTester(sources, List.of());
    }

    /**
     * Spring Boot の設定（{@code --name=value}）を加えた道具を返す。
     *
     * @param name  設定の名前
     * @param value 値
     * @return 道具
     */
    public BatchTester property(String name, String value) {
        List<String> added = new ArrayList<>(properties);
        added.add("--" + name + "=" + value);
        return new BatchTester(sources, added);
    }

    /**
     * 実行する。
     *
     * @param args サブコマンド名と引数
     * @return 結果
     */
    public BatchResult run(String... args) {
        List<String> all = new ArrayList<>(properties);
        all.addAll(List.of(args));
        synchronized (BatchTester.class) {
            PrintStream originalOut = System.out;
            PrintStream originalErr = System.err;
            Charset outCharset = originalOut.charset();
            Charset errCharset = originalErr.charset();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ByteArrayOutputStream err = new ByteArrayOutputStream();
            System.setOut(new PrintStream(new Tee(originalOut, out), true, outCharset));
            System.setErr(new PrintStream(new Tee(originalErr, err), true, errCharset));
            int exitCode;
            try {
                exitCode = BatchLauncher.run(sources, all.toArray(String[]::new));
            } finally {
                System.out.flush();
                System.err.flush();
                System.setOut(originalOut);
                System.setErr(originalErr);
            }
            return new BatchResult(exitCode, out.toString(outCharset), err.toString(errCharset));
        }
    }

    /** 元の出力にも書きながら、写しを取る。 */
    private static final class Tee extends OutputStream {

        private final OutputStream original;
        private final OutputStream captured;

        Tee(OutputStream original, OutputStream captured) {
            this.original = original;
            this.captured = captured;
        }

        @Override
        public void write(int b) throws IOException {
            original.write(b);
            captured.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            original.write(b, off, len);
            captured.write(b, off, len);
        }

        @Override
        public void flush() throws IOException {
            original.flush();
            captured.flush();
        }
    }
}
