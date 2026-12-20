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

package cherry.etude.app.common.test;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * PostgreSQL（Testcontainers）を使う試験の基底。Docker がなければ試験を飛ばす。
 *
 * <p>業務カレンダーの定義はリポジトリの {@code config/bizcal} を、ファイル領域は一時ディレクトリを使う
 * （試験の作業ディレクトリは各モジュールのディレクトリ）。アプリ名はモジュールの設定のまま使う。
 *
 * <p>colima などで Docker の socket が既定の場所にない場合は、環境変数 {@code DOCKER_HOST} と
 * {@code TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE} を設定する（README を参照）。
 */
@Testcontainers(disabledWithoutDocker = true)
public abstract class PostgresTestSupport {

    /** 試験の間、共有する PostgreSQL。 */
    @Container
    @ServiceConnection
    protected static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.7");

    /** 派生クラスが作る。 */
    protected PostgresTestSupport() {
    }

    /**
     * 試験用の設定を加える。
     *
     * @param registry 設定の登録先
     */
    @DynamicPropertySource
    static void properties(DynamicPropertyRegistry registry) {
        registry.add("app.bizcal.definition-dir", () -> "../config/bizcal");
        registry.add("app.bizcal.default-calendar", () -> "etude");
        // 値の関数は、設定を読むたびに呼ばれる。同じディレクトリを返すよう、1 度だけ作る
        String baseDirectory = tempDirectory();
        registry.add("app.file-space.base-directory", () -> baseDirectory);
    }

    private static String tempDirectory() {
        try {
            return Files.createTempDirectory("app-common-test").toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
