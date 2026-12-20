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

import cherry.etude.app.batch.core.testing.BatchTester;
import cherry.etude.app.common.test.PostgresTestSupport;
import java.nio.file.Path;
import org.junit.jupiter.api.io.TempDir;

/**
 * バッチのアプリを、Testcontainers の PostgreSQL につないで実行する試験の基底。Docker がなければ試験を飛ばす。
 * 時計は 2026-12-21（月）9 時（日本時間）で止める。
 */
public abstract class BatchTestSupport extends PostgresTestSupport {

    /** 実日付（固定の時計の日付）。 */
    protected static final String NOW = "2026-12-21T09:00:00+09:00";

    @TempDir
    protected Path baseDir;

    /**
     * 試験の設定を入れた道具を返す。
     *
     * @return 道具
     */
    protected BatchTester tester() {
        return BatchTester.of(BatchApplication.class)
                .property("spring.datasource.url", POSTGRES.getJdbcUrl())
                .property("spring.datasource.username", POSTGRES.getUsername())
                .property("spring.datasource.password", POSTGRES.getPassword())
                .property("app.bizcal.definition-dir", "../config/bizcal")
                .property("app.file-space.base-directory", baseDir.toString())
                .property("app.clock.fixed", NOW);
    }
}
