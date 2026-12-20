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

import cherry.etude.app.common.filespace.FileSpaceProperties.RunSpaceProperties;
import cherry.etude.app.common.filespace.FileSpaceProperties.SharedSpaceProperties;
import cherry.etude.app.common.filespace.FileSpaceProperties.TransferProperties;
import cherry.filespace.FileSpaces;
import cherry.filespace.config.BaseDirectory;
import cherry.filespace.config.FileSpacesConfig;
import cherry.filespace.config.RunSpaceDefinition;
import cherry.filespace.config.SharedSpaceDefinition;
import cherry.filespace.config.SpaceDefinition;
import cherry.filespace.config.TransferRule;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * ファイル領域の自動構成。{@link FileSpaces}（アプリ全体で 1 つ）の Bean を作る。
 *
 * <p>アプリは {@link FileSpaces} を注入し、処理の中で {@code openManager()} を try-with-resources で開いて閉じる。
 * 機能IDの束縛は、バッチの仕組みと画面・API の仕組みが受け持つ。
 */
@AutoConfiguration
@EnableConfigurationProperties(FileSpaceProperties.class)
public class FileSpacesAutoConfiguration {

    /** 自動構成を作る（Spring が呼ぶ）。 */
    public FileSpacesAutoConfiguration() {
    }

    /**
     * {@link FileSpaces} の Bean を作る。
     *
     * @param properties ファイル領域の設定
     * @return 初期化した {@link FileSpaces}
     * @throws IllegalStateException {@code app.file-space.base-directory} が指定されていない、または空の場合
     */
    @Bean
    @ConditionalOnMissingBean
    public FileSpaces fileSpaces(FileSpaceProperties properties) {
        String baseDirectory = properties.baseDirectory();
        if (baseDirectory == null || baseDirectory.isBlank()) {
            throw new IllegalStateException(
                    "ファイル領域が設定されていません。app.file-space.base-directory を指定してください");
        }
        return FileSpaces.initialize(toFileSpacesConfig(properties, baseDirectory));
    }

    /** 設定から、基盤の設定を組み立てる。 */
    static FileSpacesConfig toFileSpacesConfig(FileSpaceProperties properties, String baseDirectory) {
        String app = FileSpacesConfig.APP_BASE_DIRECTORY;
        List<SpaceDefinition> spaces = new ArrayList<>();
        for (Map.Entry<String, String> space : new TreeMap<>(properties.spaces()).entrySet()) {
            spaces.add(SpaceDefinition.function(space.getKey(), app, space.getValue()));
        }
        spaces.add(SpaceDefinition.temp(app, properties.tempSpace()));
        List<SharedSpaceDefinition> sharedSpaces = new ArrayList<>();
        for (Map.Entry<String, SharedSpaceProperties> shared : new TreeMap<>(properties.sharedSpaces()).entrySet()) {
            sharedSpaces.add(new SharedSpaceDefinition(shared.getKey(), app, shared.getValue().subPath(),
                    Set.copyOf(shared.getValue().functionIds())));
        }
        List<RunSpaceDefinition> runSpaces = new ArrayList<>();
        for (RunSpaceProperties run : properties.runSpaces()) {
            runSpaces.add(new RunSpaceDefinition(run.functionId(), run.runName(), app, run.subPath()));
        }
        List<TransferRule> transfers = new ArrayList<>();
        for (TransferProperties transfer : properties.transfers()) {
            transfers.add(new TransferRule(transfer.from(), transfer.to(), Set.copyOf(transfer.actions())));
        }
        return new FileSpacesConfig(
                List.of(new BaseDirectory(app, Path.of(baseDirectory))),
                spaces,
                transfers,
                sharedSpaces,
                runSpaces);
    }
}
