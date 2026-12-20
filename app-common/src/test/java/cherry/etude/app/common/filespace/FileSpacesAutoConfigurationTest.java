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

package cherry.etude.app.common.filespace;

import static org.assertj.core.api.Assertions.assertThat;

import cherry.filespace.FileSpaceManager;
import cherry.filespace.FileSpaces;
import cherry.filespace.ExecutionContext;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class FileSpacesAutoConfigurationTest {

    final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(FileSpacesAutoConfiguration.class));

    @TempDir
    Path baseDir;

    @Test
    void 基底ディレクトリがなければ起動に失敗する() {
        runner.run(context -> assertThat(context).getFailure()
                .rootCause().hasMessageContaining("app.file-space.base-directory"));
    }

    @Test
    void 設定した機能ID領域に書ける() {
        runner.withPropertyValues(
                        "app.file-space.base-directory=" + baseDir,
                        "app.file-space.spaces.func-a=functions/a")
                .run(context -> {
                    FileSpaces spaces = context.getBean(FileSpaces.class);
                    ScopedValue.where(ExecutionContext.FUNCTION_ID, "func-a").run(() -> {
                        try (FileSpaceManager manager = spaces.openManager()) {
                            manager.write(manager.currentSpace().path("x.txt"), "x".getBytes(StandardCharsets.UTF_8), false);
                        }
                    });
                    assertThat(Files.readString(baseDir.resolve("functions/a/x.txt"))).isEqualTo("x");
                });
    }
}
