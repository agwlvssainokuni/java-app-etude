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

package cherry.etude.app.batch.core.archunit;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/**
 * バッチのアプリのクラスに課す ArchUnit のルール。
 */
public final class BatchArchRules {

    private BatchArchRules() {
    }

    /** アプリのクラスは、実行の仕組み（{@code cherry.etude.app.batch.core.runner}）に依存しない。 */
    public static final ArchRule NO_INTERNAL_ACCESS = noClasses()
            .that().resideOutsideOfPackage("cherry.etude.app.batch.core..")
            .should().dependOnClassesThat().resideInAnyPackage("cherry.etude.app.batch.core.runner..")
            .as("バッチの仕組みの外のクラスは、実行の仕組み（cherry.etude.app.batch.core.runner）に依存しない")
            .allowEmptyShould(true);

    /** アプリのクラスは、機能IDや実行識別名を自分で束縛しない（{@code ScopedValue.where} を呼ばない。束縛は仕組みがする）。 */
    public static final ArchRule NO_SCOPED_VALUE_BINDING = noClasses()
            .that().resideOutsideOfPackage("cherry.etude.app.batch.core..")
            .should().callMethod(ScopedValue.class, "where", ScopedValue.class, Object.class)
            .as("バッチのアプリのクラスは ScopedValue.where を呼ばない（機能ID・実行識別名の束縛は仕組みがする）")
            .allowEmptyShould(true);
}
