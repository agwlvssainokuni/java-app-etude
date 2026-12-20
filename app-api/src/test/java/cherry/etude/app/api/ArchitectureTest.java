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

package cherry.etude.app.api;

import cherry.etude.app.core.test.AppArchRules;
import cherry.etude.app.core.test.LayerArchRules;
import cherry.etude.app.test.ArchitectureMetricsReport;
import cherry.etude.app.test.ArchitectureRules;
import cherry.filespace.archunit.FileSpaceArchRules;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    final JavaClasses classes = new ClassFileImporter()
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
            .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_JARS) // ほかのモジュール（jar）を含めない
            .importPackages("cherry.etude.app.api");

    @Test
    void ハンドラに機能IDがある() {
        AppArchRules.HANDLERS_HAVE_FUNCTION_ID.check(classes);
    }

    @Test
    void 機能IDを自分で束縛しない() {
        AppArchRules.NO_SCOPED_VALUE_BINDING.check(classes);
    }

    @Test
    void ファイル_API_を直接使わない() {
        FileSpaceArchRules.NO_DIRECT_FILE_ACCESS.check(classes);
    }

    @Test
    void パッケージが循環しない() {
        ArchitectureRules.packagesFreeOfCycles("cherry.etude.app.api").check(classes);
    }

    @Test
    void 入口は_Service_を通してデータを扱う() {
        LayerArchRules.ENTRY_POINTS_USE_SERVICES.check(classes);
    }

    @Test
    void トランザクションの境界は_Service() {
        LayerArchRules.TRANSACTIONAL_ONLY_ON_SERVICES.check(classes);
    }

    @Test
    void MapStruct_の詰め替えは_Converter() {
        LayerArchRules.CONVERTERS_ARE_NAMED_CONVERTER.check(classes);
    }

    @Test
    void メトリクスを書き出す() throws IOException {
        ArchitectureMetricsReport.write("app-api", "cherry.etude.app.api", classes,
                Path.of("build/reports/metrics/architecture.md"));
    }
}
