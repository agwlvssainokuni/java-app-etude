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

package cherry.etude.app.batch.businesscalendar;

import cherry.bizcal.Bizcal;
import cherry.bizcal.BizcalException;
import cherry.etude.app.batch.core.CommandContext;
import cherry.etude.app.batch.core.ExitStatus;
import cherry.etude.app.batch.core.BatchCommand;
import cherry.etude.app.batch.core.argument.ArgumentSpec;
import cherry.etude.app.batch.core.argument.Arguments;
import cherry.etude.app.common.bizcal.CalendarCatalog;
import cherry.filespace.FileSpaceManager;
import cherry.filespace.FileSpaces;
import cherry.filespace.SpacePath;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.Year;
import java.util.Optional;
import org.springframework.stereotype.Component;

/**
 * 営業日カレンダーの表示。業務年（年度）1 年分を、月ごとの表で出す。
 *
 * <p>{@code year} を省略すると、業務日付を含む業務年（今年度）。{@code output} を指定すると、
 * 機能ID領域（{@code app.file-space.spaces.business-calendar}）のファイルにも書く。
 */
@Component("BusinessCalendar")
public class BusinessCalendar implements BatchCommand {

    private static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .integer("year", "年度（省略時は業務日付を含む年度）").optional().min(1900).max(2999)
            .string("calendar", "カレンダーの ID（省略時は標準カレンダー）").optional()
            .string("output", "書き出すファイル（機能ID領域からの相対パス。既にあれば上書き）").optional()
            .build();

    private final Bizcal bizcal;
    private final CalendarCatalog catalog;
    private final FileSpaces fileSpaces;

    /**
     * サブコマンドを作る。
     *
     * @param bizcal     業務カレンダー
     * @param catalog    カレンダー定義
     * @param fileSpaces ファイル領域
     */
    public BusinessCalendar(Bizcal bizcal, CalendarCatalog catalog, FileSpaces fileSpaces) {
        this.bizcal = bizcal;
        this.catalog = catalog;
        this.fileSpaces = fileSpaces;
    }

    @Override
    public String description() {
        return "営業日カレンダーを表示する（既定は今年度）";
    }

    @Override
    public ArgumentSpec argumentSpec() {
        return SPEC;
    }

    @Override
    public ExitStatus execute(CommandContext context) {
        Arguments args = context.arguments();
        String calendarId = args.findString("calendar").orElse(catalog.defaultCalendar());
        String text;
        try {
            Year year = args.findInteger("year").map(Year::of).orElseGet(() -> bizcal.year(calendarId));
            LocalDate first = bizcal.firstDayOfYear(calendarId, year);
            LocalDate last = bizcal.lastDayOfYear(calendarId, year);
            text = new CalendarRenderer(bizcal, calendarId)
                    .render(year, first, last, catalog.holidayNames(calendarId, first, last));
        } catch (BizcalException e) {
            System.err.println(e.getMessage());
            return ExitStatus.ERROR;
        }
        System.out.print(text);
        Optional<String> output = args.findString("output");
        if (output.isPresent()) {
            try (FileSpaceManager manager = fileSpaces.openManager()) {
                SpacePath file = manager.currentSpace().path(output.get());
                manager.write(file, text.getBytes(StandardCharsets.UTF_8), true);
            }
            System.out.println("\n書き出しました: " + output.get());
        }
        return ExitStatus.NORMAL;
    }
}
