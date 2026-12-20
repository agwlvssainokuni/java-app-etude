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

import cherry.etude.app.batch.core.archunit.BatchArchRules;
import cherry.etude.app.test.ArchitectureMetricsReport;
import cherry.etude.app.test.ArchitectureRules;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    // 試験用のアプリ（sample）を、仕組みの利用者として検査する
    final JavaClasses sample = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.ONLY_INCLUDE_TESTS)
            .importPackages("cherry.etude.app.batch.core.sample");

    @Test
    void アプリは実行の仕組みに依存しない() {
        BatchArchRules.NO_INTERNAL_ACCESS.check(sample);
    }

    @Test
    void アプリは機能IDを束縛しない() {
        BatchArchRules.NO_SCOPED_VALUE_BINDING.check(sample);
    }

    // 仕組みそのもの（main）。ディレクトリから読む。testFixtures があると、試験の実行時に自分の main が jar で渡され、
    // パッケージの指定と DO_NOT_INCLUDE_JARS で読むと 1 つも読み込まれないため（試験の作業ディレクトリはモジュール）
    final JavaClasses main = new ClassFileImporter()
            .importPath(Path.of("build/classes/java/main"));

    @Test
    void パッケージが循環しない() {
        ArchitectureRules.packagesFreeOfCycles("cherry.etude.app.batch.core").check(main);
    }

    @Test
    void メトリクスを書き出す() throws IOException {
        ArchitectureMetricsReport.write("batch-core", "cherry.etude.app.batch.core", main,
                Path.of("build/reports/metrics/architecture.md"));
    }
}
