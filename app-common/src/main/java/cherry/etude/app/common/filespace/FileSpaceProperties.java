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

import cherry.filespace.config.TransferAction;
import java.util.List;
import java.util.Map;
import org.jspecify.annotations.Nullable;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * ファイル領域の設定（{@code app.file-space.*}）。java-cli-etude の {@code cli.file-space.*} と同じ形。
 *
 * <p>基底ディレクトリは、基盤が必須とする {@code app} の 1 つだけを持つ。
 *
 * @param baseDirectory 基底ディレクトリ {@code app} の実際のディレクトリ（必須）
 * @param tempSpace     一時領域のサブパス
 * @param spaces        機能ID領域（機能ID → サブパス）
 * @param sharedSpaces  共用領域（共用領域の ID → 設定）
 * @param runSpaces     実行領域の一覧
 * @param transfers     機能ID領域どうしの転送の許可ルールの一覧
 */
@ConfigurationProperties("app.file-space")
public record FileSpaceProperties(
        @Nullable String baseDirectory,
        @DefaultValue("temp") String tempSpace,
        @DefaultValue Map<String, String> spaces,
        @DefaultValue Map<String, SharedSpaceProperties> sharedSpaces,
        @DefaultValue List<RunSpaceProperties> runSpaces,
        @DefaultValue List<TransferProperties> transfers) {

    /**
     * 集まりを変更できない写しにする。
     */
    public FileSpaceProperties {
        spaces = Map.copyOf(spaces);
        sharedSpaces = Map.copyOf(sharedSpaces);
        runSpaces = List.copyOf(runSpaces);
        transfers = List.copyOf(transfers);
    }

    /**
     * 共用領域の設定。
     *
     * @param subPath     サブパス
     * @param functionIds 使ってよい機能ID
     */
    public record SharedSpaceProperties(String subPath, @DefaultValue List<String> functionIds) {

        /**
         * 集まりを変更できない写しにする。
         */
        public SharedSpaceProperties {
            functionIds = List.copyOf(functionIds);
        }
    }

    /**
     * 実行領域の設定。
     *
     * @param functionId 機能ID
     * @param runName    実行識別名
     * @param subPath    サブパス
     */
    public record RunSpaceProperties(String functionId, String runName, String subPath) {
    }

    /**
     * 転送の許可ルールの設定。
     *
     * @param from    送信元の機能ID
     * @param to      送信先の機能ID
     * @param actions 許可する操作
     */
    public record TransferProperties(String from, String to, @DefaultValue List<TransferAction> actions) {

        /**
         * 集まりを変更できない写しにする。
         */
        public TransferProperties {
            actions = List.copyOf(actions);
        }
    }
}
