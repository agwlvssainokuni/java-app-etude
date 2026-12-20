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

package cherry.etude.app.batch.support;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

/**
 * 日付を、曜日付きの日本語の形で出す。
 */
public final class JapaneseDates {

    private JapaneseDates() {
    }

    /**
     * 曜日の 1 文字（日〜土）を返す。
     *
     * @param date 日付
     * @return 曜日
     */
    public static String weekday(LocalDate date) {
        return date.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.JAPANESE);
    }

    /**
     * {@code 2026-12-21（月）} の形にする。
     *
     * @param date 日付
     * @return 曜日付きの日付
     */
    public static String withWeekday(LocalDate date) {
        return date + "（" + weekday(date) + "）";
    }
}
