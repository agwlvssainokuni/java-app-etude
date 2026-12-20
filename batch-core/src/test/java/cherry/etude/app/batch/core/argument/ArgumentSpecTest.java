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

package cherry.etude.app.batch.core.argument;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class ArgumentSpecTest {

    enum Action { SHOW, UPDATE, DRY_RUN }

    static final ArgumentSpec SPEC = ArgumentSpec.builder()
            .enumeration("action", Action.class, Action.SHOW, "操作")
            .date("date", "日付").optional()
            .integer("offset", 0, "オフセット").min(-31).max(31)
            .string("code", "コード").matches("[A-Z]{3}").optional()
            .bool("verbose", false, "詳しく")
            .longValue("size", "大きさ")
            .build();

    @Test
    void 指定した値と省略時の値を取り出せる() throws ArgumentException {
        Arguments args = SPEC.parse(List.of("date=2026-12-21", "size=10"));

        assertThat(args.getEnum("action", Action.class)).isEqualTo(Action.SHOW);
        assertThat(args.findDate("date")).hasValue(LocalDate.of(2026, 12, 21));
        assertThat(args.getInteger("offset")).isZero();
        assertThat(args.findString("code")).isEmpty();
        assertThat(args.getBoolean("verbose")).isFalse();
        assertThat(args.getLong("size")).isEqualTo(10L);
        assertThat(args.asMap()).containsExactly(
                org.assertj.core.api.Assertions.entry("date", "2026-12-21"),
                org.assertj.core.api.Assertions.entry("size", "10"),
                org.assertj.core.api.Assertions.entry("action", "show"),
                org.assertj.core.api.Assertions.entry("offset", "0"),
                org.assertj.core.api.Assertions.entry("verbose", "false"));
    }

    @Test
    void 列挙型は小文字の_kebab_case_で書く() throws ArgumentException {
        assertThat(SPEC.parse(List.of("action=dry-run", "size=1")).getEnum("action", Action.class))
                .isEqualTo(Action.DRY_RUN);
    }

    @Test
    void 誤りはメッセージ付きの例外() {
        assertThatThrownBy(() -> SPEC.parse(List.of("size")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("name=value の形");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "nope=1")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("未定義の引数です: nope");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "size=2")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("引数が重複しています: size");
        assertThatThrownBy(() -> SPEC.parse(List.of()))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("必須の引数がありません: size");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "date=2026/12/21")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("yyyy-MM-dd として解釈できません");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "offset=32")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("条件（31 以下）に合いません");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "code=abc")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("条件（形が [A-Z]{3}）");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "verbose=yes")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("true|false として解釈できません");
        assertThatThrownBy(() -> SPEC.parse(List.of("size=1", "action=delete")))
                .isInstanceOf(ArgumentException.class).hasMessageContaining("show|update|dry-run");
    }

    @Test
    void 定義と違う型で取り出すとプログラムの誤り() throws ArgumentException {
        Arguments args = SPEC.parse(List.of("size=1"));

        assertThatThrownBy(() -> args.getString("size")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.getString("nope")).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> args.getDate("date")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void 秘密の値はメッセージと一覧に出さない() throws ArgumentException {
        ArgumentSpec spec = ArgumentSpec.builder().integer("pin", "暗証").sensitive().max(9999).build();

        assertThat(spec.parse(List.of("pin=1234")).asMap()).containsEntry("pin", "***");
        assertThatThrownBy(() -> spec.parse(List.of("pin=99999")))
                .hasMessageContaining("秘密の値のため表示しない").hasMessageNotContaining("99999");
    }

    @Test
    void 型付きの定数で宣言して取り出せる() throws ArgumentException {
        Argument<Integer> count = Argument.required("count", ArgumentType.INTEGER, "件数")
                .withConstraint("偶数", v -> v % 2 == 0);
        ArgumentSpec spec = ArgumentSpec.builder().add(count).build();

        assertThat(spec.parse(List.of("count=4")).get(count)).isEqualTo(4);
        assertThatThrownBy(() -> spec.parse(List.of("count=3"))).hasMessageContaining("偶数");
    }

    @Test
    void 実行識別名は予約した名前() throws ArgumentException {
        assertThatThrownBy(() -> ArgumentSpec.builder().string(ArgumentSpec.RUN_NAME, "x"))
                .isInstanceOf(IllegalArgumentException.class);
        ArgumentSpec spec = ArgumentSpec.builder().runName("実行").optional().build();
        assertThat(spec.acceptsRunName()).isTrue();
        assertThat(spec.parse(List.of("run-name=r1")).runName()).hasValue("r1");
        assertThat(spec.parse(List.of()).runName()).isEmpty();
        assertThat(SPEC.parse(List.of("size=1")).runName()).isEmpty();
    }

    @Test
    void 組み立ての誤りはプログラムの誤り() {
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("n", 0, "n").min(1).build())
                .isInstanceOf(IllegalStateException.class).hasMessageContaining("省略時の値");
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "s").min(1))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().integer("n", "n").matches("x"))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().optional())
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> ArgumentSpec.builder().string("s", "s").string("s", "s"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
