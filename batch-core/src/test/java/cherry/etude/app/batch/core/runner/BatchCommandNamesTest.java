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

package cherry.etude.app.batch.core.runner;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class BatchCommandNamesTest {

    @Test
    void サブコマンド名を_Bean_名にする() {
        assertThat(BatchCommandNames.toBeanName("business-date")).hasValue("BusinessDate");
        assertThat(BatchCommandNames.toBeanName("hello")).hasValue("Hello");
        assertThat(BatchCommandNames.toBeanName("Hello")).isEmpty();
        assertThat(BatchCommandNames.toBeanName("a--b")).isEmpty();
    }

    @Test
    void Bean_名をサブコマンド名にする() {
        assertThat(BatchCommandNames.toSubcommand("BusinessDate")).hasValue("business-date");
        assertThat(BatchCommandNames.toSubcommand("businessDate")).isEmpty();
        assertThat(BatchCommandNames.toSubcommand("ABC")).hasValue("a-b-c");
    }
}
