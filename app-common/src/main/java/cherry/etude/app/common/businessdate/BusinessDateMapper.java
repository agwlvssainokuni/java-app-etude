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

package cherry.etude.app.common.businessdate;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Optional;
import org.apache.ibatis.annotations.Param;

/**
 * 表 {@code business_date} の Mapper。SQL は同じパッケージの {@code BusinessDateMapper.xml} に書く。
 *
 * <p>app-common の Mapper は {@code @MapperScan} で探さず、{@link BusinessDateAutoConfiguration} が MyBatis の設定に加える
 * （{@code @MapperScan} を置くと、各アプリの {@code @Mapper} を Spring Boot が自動で探さなくなるため）。
 */
public interface BusinessDateMapper {

    /**
     * 業務日付の行を読む。
     *
     * @param calendarId カレンダーの ID
     * @return 行。なければ空
     */
    Optional<BusinessDateRecord> find(@Param("calendarId") String calendarId);

    /**
     * 業務日付の行を加える。あれば書き換える。
     *
     * @param calendarId   カレンダーの ID
     * @param businessDate 業務日付
     * @param updatedAt    更新日時
     * @param updatedBy    更新者
     * @return 更新した行の数
     */
    int upsert(@Param("calendarId") String calendarId, @Param("businessDate") LocalDate businessDate,
            @Param("updatedAt") OffsetDateTime updatedAt, @Param("updatedBy") String updatedBy);
}
