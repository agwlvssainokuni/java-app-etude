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

package cherry.etude.app.batch.core;

/**
 * サブコマンドの終了状態と、プロセスの終了コード。
 */
public enum ExitStatus {

    /** 正常（0）。 */
    NORMAL(0),

    /** 警告（4）。処理は終えたが、知らせることがある。 */
    WARNING(4),

    /** 異常（8）。サブコマンドがない・不明・引数の誤り・実行中の例外・中断・起動の失敗も含む。 */
    ERROR(8);

    private final int code;

    ExitStatus(int code) {
        this.code = code;
    }

    /**
     * 終了コードを返す。
     *
     * @return 終了コード
     */
    public int code() {
        return code;
    }
}
