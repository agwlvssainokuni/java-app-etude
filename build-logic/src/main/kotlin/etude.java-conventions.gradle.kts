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
import org.springframework.boot.gradle.plugin.SpringBootPlugin
import java.util.concurrent.Callable

// すべての Java のモジュールに共通の設定：
// Java 25、Spring Boot の BOM、Error Prone と NullAway、-Xlint:all -Werror、
// Spotless（ライセンスヘッダ）、JaCoCo（カバレッジ）、PMD（複雑性の上限）、JUnit。
plugins {
    java
    jacoco
    pmd
    id("net.ltgt.errorprone")
    id("com.diffplug.spotless")
}

val libs = the<VersionCatalogsExtension>().named("libs")
fun lib(alias: String) = libs.findLibrary(alias).get()
fun version(alias: String) = libs.findVersion(alias).get().requiredVersion

group = "cherry.etude.app"
version = "0.0.0"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

// ライブラリの版は Spring Boot の BOM（Gradle の platform）でそろえる。
// testImplementation は implementation を引き継ぐので、テストにも同じ BOM が効く。
dependencies {
    "implementation"(platform(SpringBootPlugin.BOM_COORDINATES))
    "implementation"(lib("jspecify"))

    "errorprone"(lib("errorprone-core"))
    "errorprone"(lib("nullaway"))

    "testImplementation"(lib("spring-boot-starter-test"))
    "testImplementation"(lib("archunit-junit5"))
    "testRuntimeOnly"(lib("junit-platform-launcher"))
}

plugins.withId("java-test-fixtures") {
    dependencies {
        "testFixturesImplementation"(platform(SpringBootPlugin.BOM_COORDINATES))
        "testFixturesImplementation"(lib("jspecify"))
    }
}

// -Xlint:all -Werror により、Error Prone の警告もビルドの失敗になる。
// -parameters は、Spring が引数の名前を使うため。
tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Werror", "-parameters"))
}

// NullAway は本体（main）だけで有効にする。
tasks.named<JavaCompile>("compileJava") {
    options.errorprone.errorproneArgs.addAll(
        "-Xep:NullAway:ERROR",
        "-XepOpt:NullAway:OnlyNullMarked=true",
        "-XepOpt:NullAway:JSpecifyMode=true",
    )
}

// テストのコードでは、NullAway を無効にし、テストのメソッド名の日本語を許す（Error Prone のほかのチェックは残す）。
tasks.withType<JavaCompile>().matching { it.name != "compileJava" }.configureEach {
    options.errorprone.errorproneArgs.addAll("-Xep:NullAway:OFF", "-Xep:UnicodeInCode:OFF")
}

tasks.withType<Javadoc>().configureEach {
    (options as StandardJavadocDocletOptions).apply {
        encoding = "UTF-8"
        docEncoding = "UTF-8"
        charSet = "UTF-8"
    }
}

tasks.named<Test>("test") {
    useJUnitPlatform()

    // カバレッジの計測の仕掛けは、このリポジトリのクラス（cherry.etude.app とサブパッケージ）だけに入れる。
    extensions.configure<JacocoTaskExtension> {
        includes = listOf("cherry.etude.app.*")
    }
    // テストのあと（失敗したときも含む）に、カバレッジの報告を作る。
    finalizedBy(tasks.named("jacocoTestReport"))
}

// カバレッジの計測。Gradle の既定の版は Java 25 のクラスファイルに対応しない恐れがあるので、版を固定する。
// 報告にはメソッド・クラスごとの循環的複雑度（COMPLEXITY）も含まれる。下限の検査は設定しない。
jacoco {
    toolVersion = version("jacoco")
}

tasks.named<JacocoReport>("jacocoTestReport") {
    reports {
        html.required = true
        xml.required = true
        csv.required = false
    }
}

// 複雑性の上限（config/pmd/complexity.xml）。対象は本体（main）だけで、超えたら check が失敗する。
pmd {
    toolVersion = version("pmd")
    sourceSets = listOf(the<SourceSetContainer>()["main"])
    ruleSets = listOf()
    ruleSetFiles = files(rootDir.resolve("config/pmd/complexity.xml"))
    isConsoleOutput = true
}

// PMD が Java の標準の型を解決できるよう、ツールチェーンの JDK の jrt-fs.jar を補助のクラスパスに加える
// （加えないと、PMD を動かしている JDK のものを使い、警告を出す）。
tasks.withType<Pmd>().configureEach {
    val jrtFs = javaLauncher.map { it.metadata.installationPath.file("lib/jrt-fs.jar") }
    classpath = classpath?.plus(files(jrtFs)) ?: files(jrtFs)
}

// ライセンスヘッダの付与（spotlessApply）と確認（spotlessCheck。check に含まれる）。
// Spotless の java は package-info.java を対象から外すので、別の format で対象にする。
spotless {
    java {
        licenseHeader(etude.LICENSE_HEADER, etude.JAVA_HEADER_DELIMITER)
    }
    format("javaPackageInfo") {
        target(files(Callable { the<SourceSetContainer>().map { it.allJava.matching { include("**/package-info.java") } } }))
        licenseHeader(etude.LICENSE_HEADER, etude.JAVA_HEADER_DELIMITER)
    }
    kotlinGradle {
        licenseHeader(etude.LICENSE_HEADER, etude.KOTLIN_HEADER_DELIMITER)
    }
}
