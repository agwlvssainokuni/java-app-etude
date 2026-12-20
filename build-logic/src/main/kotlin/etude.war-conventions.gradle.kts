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

// 画面・API のアプリ（app-web・app-api）。成果物は 2 つ。
// - bootWar（<モジュール名>.war）：java -jar で起動でき、外部の Tomcat 11 にも置ける。
//   組み込みの Tomcat は WEB-INF/lib-provided に入り、外部の Tomcat では使われない。
// - war（<モジュール名>-plain.war）：外部の Tomcat に置く専用（組み込みの Tomcat を含まない）。
// アプリは SpringBootServletInitializer を継承した起動クラスを持つ。
plugins {
    war
    id("etude.java-conventions")
    id("org.springframework.boot")
}

val libs = the<VersionCatalogsExtension>().named("libs")

// 外部の Tomcat が持つもの（Tomcat の本体）だけを providedRuntime にする。
// spring-boot-starter-tomcat は Spring Boot と Spring の本体も連れてくるので、providedRuntime に置くと
// それらが WEB-INF/lib から外れ、外部の Tomcat で起動しなくなる。Tomcat の本体だけの -runtime を使う。
// providedRuntime は implementation を引き継がないので、BOM をここにも入れる。
dependencies {
    "providedRuntime"(platform(org.springframework.boot.gradle.plugin.SpringBootPlugin.BOM_COORDINATES))
    "providedRuntime"(libs.findLibrary("spring-boot-starter-tomcat-runtime").get())
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootWar>("bootWar") {
    archiveFileName = "${project.name}.war"
}

tasks.named<War>("war") {
    archiveFileName = "${project.name}-plain.war"
}

// bootRun はリポジトリのルートで動かす（設定の相対パス config/・var/ をルートからたどるため）。
tasks.named<org.springframework.boot.gradle.tasks.run.BootRun>("bootRun") {
    workingDir = rootDir
}
