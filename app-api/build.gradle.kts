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

// APIのアプリ（WAR。実行可能 WAR としても、外部の Tomcat 11 へのデプロイ可能 WAR としても動く）。
plugins {
    id("etude.war-conventions")
    id("etude.mapstruct-conventions")
}

dependencies {
    testImplementation(project(":test-support"))
    implementation(project(":app-common"))
    implementation(libs.spring.boot.starter.webmvc)
    implementation(libs.spring.boot.starter.security.oauth2.resource.server)

    testImplementation(testFixtures(project(":app-common")))
    testImplementation(libs.spring.boot.starter.webmvc.test)
    testImplementation(libs.spring.boot.starter.security.oauth2.resource.server.test)
    testImplementation(testFixtures(libs.file.space.manager))
}
