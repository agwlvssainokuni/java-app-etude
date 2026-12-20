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

package cherry.etude.app;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import cherry.etude.app.test.ArchitectureMetricsReport;
import cherry.etude.app.test.ArchitectureRules;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    // main のクラスはディレクトリから読む。testFixtures があると、試験の実行時に自分の main が jar で渡され、
    // パッケージの指定と DO_NOT_INCLUDE_JARS で読むと 1 つも読み込まれないため（試験の作業ディレクトリはモジュール）
    final JavaClasses classes = new ClassFileImporter()
            .importPath(Path.of("build/classes/java/main"));

    @Test
    void 共通基盤は共通業務に依存しない() {
        noClasses().that().resideInAPackage("cherry.etude.app.core..")
                .should().dependOnClassesThat().resideInAPackage("cherry.etude.app.common..")
                .check(classes);
    }

    @Test
    void 共通基盤のパッケージが循環しない() {
        ArchitectureRules.packagesFreeOfCycles("cherry.etude.app.core").check(classes);
    }

    @Test
    void 共通業務のパッケージが循環しない() {
        ArchitectureRules.packagesFreeOfCycles("cherry.etude.app.common").check(classes);
    }

    @Test
    void メトリクスを書き出す() throws IOException {
        ArchitectureMetricsReport.write("app-common", "cherry.etude.app", classes,
                Path.of("build/reports/metrics/architecture.md"));
    }
}
