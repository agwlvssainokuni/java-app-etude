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

/**
 * 業務日付の保存先（PostgreSQL の表 {@code business_date}）。managed 方式のカレンダーの業務日付を保持する。
 *
 * <p>読むたびに DB を参照する（手元に持たない）ので、ほかのアプリが更新した値もすぐに見える。
 */
public class MyBatisBusinessDateStore implements BusinessDateStore {

    private final BusinessDateMapper mapper;
    private final Clock clock;
    private final String defaultUpdatedBy;

    /**
     * 保存先を作る。
     *
     * @param mapper           表 {@code business_date} の Mapper
     * @param clock            更新日時に使う時計
     * @param defaultUpdatedBy {@link #setBusinessDate(String, LocalDate)} で記録する更新者
     */
    public MyBatisBusinessDateStore(BusinessDateMapper mapper, Clock clock, String defaultUpdatedBy) {
        this.mapper = mapper;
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
        return mapper.find(calendarId);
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
        mapper.upsert(calendarId, date, now, updatedBy);
        return new BusinessDateRecord(calendarId, date, now, updatedBy);
    }
}
