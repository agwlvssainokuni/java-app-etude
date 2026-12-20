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

import cherry.bizcal.spi.BusinessDateStore;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.springframework.jdbc.core.simple.JdbcClient;

/**
 * 業務日付の保存先（PostgreSQL の表 {@code business_date}）。managed 方式のカレンダーの業務日付を保持する。
 *
 * <p>読むたびに DB を参照する（手元に持たない）ので、ほかのアプリが更新した値もすぐに見える。
 */
public class JdbcBusinessDateStore implements BusinessDateStore {

    private final JdbcClient jdbc;
    private final Clock clock;
    private final String defaultUpdatedBy;

    /**
     * 保存先を作る。
     *
     * @param jdbc             DB の窓口
     * @param clock            更新日時に使う時計
     * @param defaultUpdatedBy {@link #setBusinessDate(String, LocalDate)} で記録する更新者
     */
    public JdbcBusinessDateStore(JdbcClient jdbc, Clock clock, String defaultUpdatedBy) {
        this.jdbc = jdbc;
        this.clock = clock;
        this.defaultUpdatedBy = defaultUpdatedBy;
    }

    @Override
    public Optional<LocalDate> getBusinessDate(String calendarId) {
        return find(calendarId).map(BusinessDateRecord::businessDate);
    }

    @Override
    public void setBusinessDate(String calendarId, LocalDate date) {
        save(calendarId, date, defaultUpdatedBy);
    }

    /**
     * 保存している業務日付を、更新日時・更新者と合わせて返す。
     *
     * @param calendarId カレンダーの ID
     * @return 保存している行。なければ空
     */
    public Optional<BusinessDateRecord> find(String calendarId) {
        return jdbc.sql("""
                SELECT calendar_id, business_date, updated_at, updated_by
                  FROM business_date
                 WHERE calendar_id = :calendarId
                """)
                .param("calendarId", calendarId)
                .query((rs, rowNum) -> new BusinessDateRecord(
                        rs.getString("calendar_id"),
                        rs.getObject("business_date", LocalDate.class),
                        rs.getObject("updated_at", OffsetDateTime.class),
                        rs.getString("updated_by")))
                .optional();
    }

    /**
     * 業務日付を保存する（なければ加え、あれば書き換える）。
     *
     * @param calendarId カレンダーの ID
     * @param date       業務日付
     * @param updatedBy  更新者
     * @return 保存した行
     */
    public BusinessDateRecord save(String calendarId, LocalDate date, String updatedBy) {
        // PostgreSQL の timestamptz はマイクロ秒まで。返す値と保存した値をそろえるため、時計の値を切り捨てる
        // （Linux の時計はナノ秒まで返す）
        OffsetDateTime now = OffsetDateTime.now(clock).truncatedTo(ChronoUnit.MICROS);
        jdbc.sql("""
                INSERT INTO business_date (calendar_id, business_date, updated_at, updated_by)
                VALUES (:calendarId, :businessDate, :updatedAt, :updatedBy)
                ON CONFLICT (calendar_id) DO UPDATE
                   SET business_date = EXCLUDED.business_date,
                       updated_at = EXCLUDED.updated_at,
                       updated_by = EXCLUDED.updated_by
                """)
                .param("calendarId", calendarId)
                .param("businessDate", date)
                .param("updatedAt", now)
                .param("updatedBy", updatedBy)
                .update();
        return new BusinessDateRecord(calendarId, date, now, updatedBy);
    }
}
