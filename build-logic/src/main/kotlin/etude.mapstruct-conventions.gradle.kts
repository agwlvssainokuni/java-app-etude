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

import net.ltgt.gradle.errorprone.errorprone

// DTO と model の詰め替え（MapStruct）を使うモジュールの設定。etude.java-conventions と合わせて使う。
// - 生成した Mapper は Spring の Bean にし、コンストラクタで注入する。
// - 写し先の項目に写し漏れがあればコンパイルエラーにする（unmappedTargetPolicy=ERROR）。
// - 注釈処理があると -Xlint:processing が「どのプロセッサも扱わない注釈」（@RestController など）を警告し、
//   -Werror で失敗するので、この警告だけを止める。
// - 生成したコードは Error Prone（NullAway を含む）の検査から外す（生成コードの null の確認を NullAway が誤りとするため）。
plugins {
    java
    id("net.ltgt.errorprone")
}

val libs = the<VersionCatalogsExtension>().named("libs")
fun lib(alias: String) = libs.findLibrary(alias).get()

dependencies {
    "implementation"(lib("mapstruct"))
    "annotationProcessor"(lib("mapstruct-processor"))
}

tasks.named<JavaCompile>("compileJava") {
    options.compilerArgs.addAll(
        listOf(
            "-Amapstruct.defaultComponentModel=spring",
            "-Amapstruct.defaultInjectionStrategy=constructor",
            "-Amapstruct.unmappedTargetPolicy=ERROR",
            "-Xlint:-processing",
        ),
    )
    options.errorprone.excludedPaths = ".*/build/generated/.*"
}
