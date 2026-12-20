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

package etude

/**
 * ライセンスヘッダ（LICENSE の付録の定型文）。すべての対象で同じものを使う。
 *
 * `$YEAR` は Spotless が年に置き換える。Spotless はヘッダと本文の間に空行を足さないので、
 * 空行 1 行をこの定数の末尾に含める。
 */
val LICENSE_HEADER: String = listOf(
    "/*",
    " * Copyright \$YEAR agwlvssainokuni",
    " *",
    " * Licensed under the Apache License, Version 2.0 (the \"License\");",
    " * you may not use this file except in compliance with the License.",
    " * You may obtain a copy of the License at",
    " *",
    " *     http://www.apache.org/licenses/LICENSE-2.0",
    " *",
    " * Unless required by applicable law or agreed to in writing, software",
    " * distributed under the License is distributed on an \"AS IS\" BASIS,",
    " * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.",
    " * See the License for the specific language governing permissions and",
    " * limitations under the License.",
    " */",
    "",
).joinToString("\n", postfix = "\n")

/** Java の区切り：ヘッダの後ろに残す最初の行。package-info.java の Javadoc と @NullMarked も残す。 */
const val JAVA_HEADER_DELIMITER: String = """(package |import |/\*\*|@)"""

/** Kotlin のスクリプトの区切り：空白で始まらず、コメントの始まりでもない最初の行。 */
const val KOTLIN_HEADER_DELIMITER: String = """(?!/\*)\S"""
