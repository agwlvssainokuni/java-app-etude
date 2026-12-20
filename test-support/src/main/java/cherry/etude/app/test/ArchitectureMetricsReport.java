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

package cherry.etude.app.test;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.library.metrics.ArchitectureMetrics;
import com.tngtech.archunit.library.metrics.ComponentDependencyMetrics;
import com.tngtech.archunit.library.metrics.LakosMetrics;
import com.tngtech.archunit.library.metrics.MetricsComponent;
import com.tngtech.archunit.library.metrics.MetricsComponents;
import com.tngtech.archunit.library.metrics.VisibilityMetrics;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * パッケージ間の依存のメトリクス（ArchUnit の {@link ArchitectureMetrics}）を Markdown に書き出す。数値を記録して傾向を見るためのもので、
 * 上限の検査はしない。各モジュールの試験から呼び、{@code build/reports/metrics/architecture.md} に書く。
 *
 * <ul>
 *   <li>Robert C. Martin のメトリクス：Ca（被依存）・Ce（依存）・I（不安定度）・A（抽象度）・D（主系列からの距離）</li>
 *   <li>Lakos のメトリクス：CCD・ACD・RACD・NCCD</li>
 *   <li>可視性のメトリクス：RV（パッケージごと）・ARV・GRV</li>
 * </ul>
 */
public final class ArchitectureMetricsReport {

    private ArchitectureMetricsReport() {
    }

    /**
     * メトリクスを書き出す。部品（component）は、パッケージ（サブパッケージは別の部品）。
     *
     * @param title       見出し（モジュール名など）
     * @param rootPackage 対象の根のパッケージ（表では、ここからの相対の名前で出す）
     * @param classes     対象のクラス
     * @param output      書き出すファイル
     * @throws IOException 書き出しに失敗した場合
     */
    public static void write(String title, String rootPackage, JavaClasses classes, Path output) throws IOException {
        if (classes.isEmpty()) {
            // 読み込みの指定を誤ると、空の報告が黙って書き出される。気づけるよう失敗させる
            throw new IllegalArgumentException("検査するクラスがありません（読み込みの指定を確かめてください）: " + rootPackage);
        }
        MetricsComponents<JavaClass> components = MetricsComponents.from(classes, JavaClass::getPackageName);
        List<String> packages = components.stream().map(MetricsComponent::getIdentifier).sorted().toList();
        ComponentDependencyMetrics martin = ArchitectureMetrics.componentDependencyMetrics(components);
        LakosMetrics lakos = ArchitectureMetrics.lakosMetrics(components);
        VisibilityMetrics visibility = ArchitectureMetrics.visibilityMetrics(components);

        StringBuilder sb = new StringBuilder();
        sb.append("# アーキテクチャのメトリクス：").append(title).append("\n\n");
        sb.append("## パッケージ間の依存（Robert C. Martin）\n\n");
        sb.append("| パッケージ | Ca | Ce | I | A | D | RV |\n|---|--:|--:|--:|--:|--:|--:|\n");
        for (String p : packages) {
            sb.append("| ").append(relative(rootPackage, p))
                    .append(" | ").append(martin.getAfferentCoupling(p))
                    .append(" | ").append(martin.getEfferentCoupling(p))
                    .append(" | ").append(format(martin.getInstability(p)))
                    .append(" | ").append(format(martin.getAbstractness(p)))
                    .append(" | ").append(format(martin.getNormalizedDistanceFromMainSequence(p)))
                    .append(" | ").append(format(visibility.getRelativeVisibility(p)))
                    .append(" |\n");
        }
        sb.append("\n## 依存の累積（Lakos）と可視性\n\n| 指標 | 値 |\n|---|--:|\n");
        sb.append("| CCD（累積部品依存） | ").append(lakos.getCumulativeComponentDependency()).append(" |\n");
        sb.append("| ACD（平均部品依存） | ").append(format(lakos.getAverageComponentDependency())).append(" |\n");
        sb.append("| RACD（相対平均部品依存） | ").append(format(lakos.getRelativeAverageComponentDependency())).append(" |\n");
        sb.append("| NCCD（正規化累積部品依存） | ").append(format(lakos.getNormalizedCumulativeComponentDependency())).append(" |\n");
        sb.append("| ARV（平均相対可視性） | ").append(format(visibility.getAverageRelativeVisibility())).append(" |\n");
        sb.append("| GRV（全体の相対可視性） | ").append(format(visibility.getGlobalRelativeVisibility())).append(" |\n");

        Files.createDirectories(output.toAbsolutePath().getParent());
        Files.writeString(output, sb.toString(), StandardCharsets.UTF_8);
    }

    private static String relative(String root, String pkg) {
        if (pkg.equals(root)) {
            return "（" + root + "）";
        }
        return pkg.startsWith(root + ".") ? pkg.substring(root.length() + 1) : pkg;
    }

    private static String format(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }
}
