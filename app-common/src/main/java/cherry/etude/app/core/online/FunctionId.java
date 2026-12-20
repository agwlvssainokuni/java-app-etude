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

package cherry.etude.app.core.online;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 画面・API のハンドラ（Controller のメソッド）の機能ID。クラスに付けると、そのクラスのすべてのハンドラの既定になり、
 * メソッドに付けると、そのメソッドだけを上書きする。
 *
 * <p>ハンドラを呼ぶ間（引数の解決・メソッドの実行・戻り値の書き出し）、基盤の {@code ExecutionContext.FUNCTION_ID} に束縛する。
 * 画面の描画と {@code @ExceptionHandler} は束縛の外。アプリのハンドラには必ず付ける（ないと起動に失敗する）。
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface FunctionId {

    /**
     * 機能ID。
     *
     * @return 機能ID
     */
    String value();
}
