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

import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.lang.ArchRule;

/** 各モジュールで共通に使う ArchUnit の規則。 */
public final class ArchitectureRules {

    private ArchitectureRules() {
    }

    /**
     * 基点のパッケージの直下のパッケージ（と、その下）どうしが、互いに参照し合わない（循環しない）こと。
     *
     * <p>例：基点が {@code cherry.etude.app.common} なら、{@code bizcal} と {@code businessdate} が両方向に参照していると違反。
     * 基点のパッケージに直接置いたクラスは対象にしない。
     *
     * @param rootPackage 基点のパッケージ
     * @return 規則
     */
    public static ArchRule packagesFreeOfCycles(String rootPackage) {
        return slices().matching(rootPackage + ".(*)..")
                .namingSlices("$1")
                .should().beFreeOfCycles()
                .as(rootPackage + " の直下のパッケージどうしが循環しない");
    }
}
