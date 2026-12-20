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

// 共通のビルド設定（convention plugin）は build-logic に置く。
pluginManagement {
    includeBuild("build-logic")
}

dependencyResolutionManagement {
    repositories {
        mavenCentral()
        // OpenSAML（画面の SAML 連携で Spring Security が使う）は Maven Central になく、Shibboleth のリポジトリにある。
        // このリポジトリからは OpenSAML とその依存（Shibboleth）だけを取る
        exclusiveContent {
            forRepository {
                maven("https://build.shibboleth.net/maven/releases/") { name = "shibboleth" }
            }
            filter {
                includeGroup("org.opensaml")
                includeGroupAndSubgroups("net.shibboleth")
            }
        }
    }
}

rootProject.name = "java-app-etude"

include(
    "app-common",   // 共通ライブラリ（ファイル領域・業務カレンダー・業務日付の保存先・DB）
    "batch-core",   // バッチの仕組み（java-cli-etude を真似る）
    "app-batch",    // バッチのアプリ（実行可能 JAR）
    "app-web",      // 画面（WAR。SAML ログイン）
    "app-api",      // API（WAR。OAuth2 Resource Server）
    "test-support", // 試験だけで使う道具（アーキテクチャのメトリクスの書き出し）
)

// 部品のライブラリを git submodule（vendor/）に置き、複合ビルドで取り込む。
// 依存は座標で書き、Gradle がこれらのビルドの成果物に置き換える。
// clone 後は git submodule update --init で取得する。
includeBuild("vendor/java-file-space-manager")   // cherry.filespace:java-file-space-manager
includeBuild("vendor/java-business-validator")   // cherry:business-validator（と business-validator-assertj）
includeBuild("vendor/java-business-calendar")    // cherry:business-calendar
