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

package cherry.etude.app.api.businessdate;

import cherry.etude.app.common.businessdate.BusinessDateStatus;
import java.time.Year;
import java.time.YearMonth;
import org.mapstruct.Mapper;

/**
 * 業務日付の状態（model）を、API の応答（DTO）に詰め替える（MapStruct。名前は MyBatis の Mapper と区別して Converter にする）。実装は MapStruct が生成する（Spring の Bean になる）。
 *
 * <p>同じ名前の項目はそのまま写す。型が違う項目は、下の default メソッドで変換する。
 */
@Mapper
public interface BusinessDateResponseConverter {

    /**
     * 応答を作る。
     *
     * @param status 業務日付の状態
     * @return 応答
     */
    BusinessDateResponse toResponse(BusinessDateStatus status);

    /**
     * 業務年月を {@code yyyy-MM} にする。
     *
     * @param yearMonth 業務年月
     * @return {@code yyyy-MM}
     */
    default String yearMonth(YearMonth yearMonth) {
        return yearMonth.toString();
    }

    /**
     * 業務年を数にする。
     *
     * @param year 業務年
     * @return 年
     */
    default int year(Year year) {
        return year.getValue();
    }
}
