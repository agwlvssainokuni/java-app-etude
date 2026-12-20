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

package cherry.etude.app.core.test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noMethods;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;

/**
 * 層分け（docs/plan.md の「層分け」）を守らせる ArchUnit のルール。共通業務（app-common）と各アプリで使う。
 *
 * <p>層は、入口（Controller・BatchCommand）→ Service（ユースケース）→ model、と Service → データアクセス（MyBatis の
 * Mapper・保存先）の一方向。名前の決めごと（{@code …Service}・{@code …Mapper}・{@code …Store}・{@code …Converter}）で層を見分ける。
 */
public final class LayerArchRules {

    private static final String TRANSACTIONAL = "org.springframework.transaction.annotation.Transactional";
    private static final String MAPSTRUCT_MAPPER = "org.mapstruct.Mapper";

    private LayerArchRules() {
    }

    /** 入口：Controller と、バッチのコマンド（BatchCommand）。 */
    private static final DescribedPredicate<JavaClass> ENTRY_POINTS = DescribedPredicate.describe(
            "入口（Controller・BatchCommand）",
            c -> c.isMetaAnnotatedWith("org.springframework.stereotype.Controller")
                    || c.isAssignableTo("cherry.etude.app.batch.core.BatchCommand"));

    /** データアクセス：MyBatis の Mapper（名前が …Mapper のインタフェース。MapStruct のものを除く）と保存先（…Store）。 */
    private static final DescribedPredicate<JavaClass> DATA_ACCESS = DescribedPredicate.describe(
            "データアクセス（MyBatis の …Mapper・…Store）",
            c -> c.getPackageName().startsWith("cherry.etude.app.")
                    && ((c.isInterface() && c.getSimpleName().endsWith("Mapper") && !c.isAnnotatedWith(MAPSTRUCT_MAPPER))
                            || c.getSimpleName().endsWith("Store")));

    /** 入口は、データアクセスを直接使わない（Service を通す）。 */
    public static final ArchRule ENTRY_POINTS_USE_SERVICES = noClasses()
            .that(ENTRY_POINTS)
            .should().dependOnClassesThat(DATA_ACCESS)
            .as("入口（Controller・BatchCommand）は MyBatis の Mapper と保存先を直接使わない（Service を通す）")
            .allowEmptyShould(true);

    /** トランザクションの境界は Service（名前が …Service）だけ。 */
    public static final ArchRule TRANSACTIONAL_ONLY_ON_SERVICES = CompositeArchRule
            .of(noClasses().that().haveSimpleNameNotEndingWith("Service")
                    .should().beAnnotatedWith(TRANSACTIONAL).allowEmptyShould(true))
            .and(noMethods().that().areDeclaredInClassesThat().haveSimpleNameNotEndingWith("Service")
                    .should().beAnnotatedWith(TRANSACTIONAL).allowEmptyShould(true))
            .as("@Transactional は Service（…Service）だけに付ける");

    /** MapStruct の詰め替えの名前は …Converter（MyBatis の …Mapper と区別する）。 */
    public static final ArchRule CONVERTERS_ARE_NAMED_CONVERTER = classes()
            .that().areAnnotatedWith(MAPSTRUCT_MAPPER)
            .should().haveSimpleNameEndingWith("Converter")
            .as("MapStruct の @Mapper の名前は …Converter")
            .allowEmptyShould(true);

    /** 共通業務の model（record）は、Spring と MyBatis に依存しない。 */
    public static final ArchRule MODELS_ARE_PLAIN = noClasses()
            .that().areRecords().and().resideInAPackage("cherry.etude.app.common..")
            .should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "org.apache.ibatis..",
                    "org.mybatis..")
            .as("共通業務の model（record）は Spring と MyBatis に依存しない")
            .allowEmptyShould(true);
}
