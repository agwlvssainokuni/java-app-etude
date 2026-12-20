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

package cherry.etude.app.common.test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import cherry.etude.app.common.web.FunctionId;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

/**
 * 画面・API のアプリのクラスに課す ArchUnit のルール。
 */
public final class AppArchRules {

    private AppArchRules() {
    }

    /** アプリのクラスは、機能IDを自分で束縛しない（{@code ScopedValue.where} を呼ばない。束縛は仕組みがする）。 */
    public static final ArchRule NO_SCOPED_VALUE_BINDING = noClasses()
            .that().resideOutsideOfPackages("cherry.etude.app.common..", "cherry.etude.app.batch.core..")
            .should().callMethod(ScopedValue.class, "where", ScopedValue.class, Object.class)
            .as("アプリのクラスは ScopedValue.where を呼ばない（機能IDの束縛は仕組みがする）")
            .allowEmptyShould(true);

    /** Controller のハンドラには、メソッドかクラスに機能ID（{@link FunctionId}）がある。 */
    public static final ArchRule HANDLERS_HAVE_FUNCTION_ID = methods()
            .that().areMetaAnnotatedWith("org.springframework.web.bind.annotation.RequestMapping")
            .and().areDeclaredInClassesThat().areMetaAnnotatedWith("org.springframework.stereotype.Controller")
            .should(haveFunctionId())
            .as("Controller のハンドラには、メソッドかクラスに @FunctionId がある")
            .allowEmptyShould(true);

    private static ArchCondition<JavaMethod> haveFunctionId() {
        return new ArchCondition<>("have @FunctionId on the method or the class") {
            @Override
            public void check(JavaMethod method, ConditionEvents events) {
                boolean satisfied = method.isAnnotatedWith(FunctionId.class)
                        || method.getOwner().isAnnotatedWith(FunctionId.class);
                events.add(new SimpleConditionEvent(method, satisfied,
                        method.getFullName() + (satisfied ? " に機能IDがある" : " に機能ID（@FunctionId）がない")));
            }
        };
    }
}
