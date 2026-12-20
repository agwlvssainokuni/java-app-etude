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

// 共通ライブラリ：ファイル領域・業務カレンダー・業務日付の保存先・DB・業務チェックの共通の部品。
plugins {
    id("etude.library-conventions")
    `java-test-fixtures`
}

dependencies {
    testImplementation(project(":test-support"))
    api(libs.spring.boot.starter)
    api(libs.file.space.manager)
    api(libs.business.validator)
    api(libs.business.calendar)

    // 画面・API の部品（機能IDの束縛など）。Spring MVC は画面・API のアプリが入れる（バッチには入れない）
    compileOnly(libs.spring.boot.starter.webmvc)
    testImplementation(libs.spring.boot.starter.webmvc)
    testImplementation(libs.spring.boot.starter.webmvc.test)

    // 業務日付の保存先（PostgreSQL。MyBatis の XML マッパーで読み書きする）と、そのマイグレーション（Flyway。各アプリの起動時に実行する）
    api(libs.mybatis.spring.boot.starter)
    implementation(libs.spring.boot.starter.flyway)
    runtimeOnly(libs.flyway.database.postgresql)
    runtimeOnly(libs.postgresql)

    // DB の試験は Testcontainers の PostgreSQL で行う（Docker がなければ飛ばす）。
    // 試験の基底（PostgresTestSupport）は testFixtures に置き、各アプリの試験でも使う。
    testFixturesApi(libs.spring.boot.starter.test)
    testFixturesApi(libs.spring.boot.testcontainers)
    testFixturesApi(libs.testcontainers.postgresql)
    testFixturesApi(libs.testcontainers.junit.jupiter)
    testFixturesApi(libs.archunit.junit5)
    testImplementation(testFixtures(libs.file.space.manager))
}
