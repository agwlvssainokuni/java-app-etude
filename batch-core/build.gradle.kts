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

// バッチの仕組み（java-cli-etude を真似る）。アプリが依存するライブラリで、テストの道具は testFixtures で配る。
plugins {
    id("etude.library-conventions")
    `java-test-fixtures`
}

dependencies {
    api(libs.spring.boot.starter)
    api(libs.file.space.manager)

    testFixturesApi(libs.archunit.junit5)

    testImplementation(project(":test-support"))
}
