# java-app-etude 開発計画

Spring Boot で、画面・API・バッチから成るアプリ一式の枠組みを作る。

## 1. 決定事項

| 項目 | 決定 |
|---|---|
| 言語・ビルド | Java 25、Gradle Kotlin DSL、バージョンカタログ（`gradle/libs.versions.toml`） |
| Spring Boot | 4.2.1（java-cli-etude と同じ版） |
| 静的検査 | Error Prone、NullAway（JSpecify、`@NullMarked`）、`-Xlint:all -Werror`、Spotless（ライセンスヘッダ）、JaCoCo、ArchUnit、PMD（複雑性の上限。8章） |
| group・パッケージ | `cherry.etude.app`（例：`cherry.etude.app.web`、`cherry.etude.app.api`、`cherry.etude.app.batch`） |
| 画面と API | 別のアプリ。画面から API は呼ばない |
| WAR | 実行可能 WAR としても、外部の Tomcat 11 へのデプロイ可能 WAR としても動かす |
| バッチの仕組み | java-cli-etude を真似て、このリポジトリの中に作り直す（java-cli-etude には依存しない） |
| DB | PostgreSQL |
| 認証・認可 | 画面は Keycloak と SAML 連携、API は Keycloak の OIDC アクセストークン（JWT） |
| コンテナ | PostgreSQL と Keycloak を podman または docker で動かす |
| オフセットの単位 | 既定は暦日。`unit=workday` で営業日も選べる |
| 今年度 | java-business-calendar の業務年（カレンダー定義の開始月で区切る）。業務日付を含む業務年を今年度とする |

### submodule（`vendor/` に置き、`includeBuild` で取り込む）

| submodule | 依存の座標 | パッケージ |
|---|---|---|
| `vendor/java-file-space-manager` | `cherry.filespace:java-file-space-manager` | `cherry.filespace` |
| `vendor/java-business-validator` | `cherry:business-validator`（テスト用に `cherry:business-validator-assertj`） | `cherry.bizval` |
| `vendor/java-business-calendar` | `cherry:business-calendar` | `cherry.bizcal` |

## 2. モジュール構成

```
java-app-etude/
├── settings.gradle.kts        … include と、vendor/* の includeBuild
├── gradle/libs.versions.toml
├── build-logic/               … 共通のビルド設定（convention plugin）
├── vendor/                    … submodule ×3
├── app-common/                … 共通ライブラリ（java-library）
├── app-web/                   … 画面（WAR、SAML ログイン）
├── app-api/                   … API（WAR、OAuth2 Resource Server）
├── batch-core/                … バッチの仕組み（java-cli-etude を真似る。ライブラリ）
├── app-batch/                 … バッチのアプリ（実行可能 JAR）
├── config/
│   ├── bizcal/                … カレンダー定義（calendars/、holiday-sets/ の YAML）
│   └── saml/                  … 開発用の SP 署名鍵
├── compose/
│   ├── compose.yaml           … PostgreSQL と Keycloak（podman / docker 共通）
│   ├── postgres/init/         … DB 作成（appdb、keycloakdb）
│   └── keycloak/              … realm の import 定義（JSON）
└── docs/
```

- **app-common**：パッケージで「共通基盤」と「共通業務」に分ける。共通基盤は共通業務に依存しない（ArchUnit で検査する）。
  - 共通基盤（`cherry.etude.app.core`）：業務に依存しない部品。
    - `online`：画面・API（オンライン）での機能ID（`@FunctionId`）の束縛。
    - `filespace`：`FileSpaces` の自動構成。設定は `app.file-space.*` から読み、組み立て方は java-cli-etude の `FileSpacesConfiguration` に倣う。
    - `bizcal`：`Bizcal` の自動構成（`YamlCalendarSource` を使う）。
    - 試験の部品（testFixtures の `cherry.etude.app.core.test`）：`PostgresTestSupport`、`AppArchRules`、`LayerArchRules`。
  - 共通業務（`cherry.etude.app.common`）：画面・API・バッチで共有する業務の処理。機能ごとにパッケージを作る。
    - `businessdate`：業務日付の参照と更新（`BusinessDateService`）、保存先（`BusinessDateStore` の MyBatis 実装）。
  - DB：Flyway のマイグレーション。
- web / api / batch はどれも app-common に依存する。web と api は互いに依存しない。

### 層分け

機能ごとにパッケージを作り（package by feature）、その中を層で分ける。業務の処理は共通業務（`cherry.etude.app.common.<機能>`）に置いて画面・API・バッチで共有し、各アプリ（`cherry.etude.app.{web,api,batch}.<機能>`）には入口だけを置く。1 つのアプリだけで使う業務の処理は、そのアプリの機能のパッケージに同じ層分けで置いてよい。

| 層 | 名前 | 置く場所 | すること | しないこと |
|---|---|---|---|---|
| 入口 | `…Controller`・BatchCommand・`…Request`/`…Response`・`…Converter`（MapStruct） | 各アプリ | 入力の受け取り、認可、DTO と model の詰め替え、Service の呼び出し | SQL、業務ルール |
| Service | `…Service` | 共通業務（または各アプリ） | ユースケース、トランザクションの境界（`@Transactional`）、業務チェック | HTTP・画面・コマンドラインのこと |
| model | record（`…Record`・`…Status` など）、業務チェックの規則（`…Rules`） | 共通業務 | 値と規則 | Spring・MyBatis への依存 |
| データアクセス | MyBatis の `…Mapper`（＋同じ名前の XML）、保存先 `…Store` | 共通業務（または各アプリ） | DB の読み書き | 業務の判断 |

- 依存は、入口 → Service → model と、Service → データアクセスの一方向。
- リポジトリの interface は挟まない（MyBatis の Mapper のインタフェースが DB との境目）。MyBatis は model に直接写し、表と model がずれたら行の record を別に作る。
- DTO と model の詰め替えは入口の層だけでする（MapStruct の `…Converter`）。
- 入力のチェックの分担：
  - 単項目チェック（必須・形式・桁数など）と、省略時の値の補い（標準カレンダーなど）は入口がする。Service に渡す Command は、型付きで必須の項目が埋まった状態にする。
  - 業務チェックは Service がする。1 つの指示に 1 つの検査定義（`…Rules`。java-business-validator）を作り、仕様書の業務チェックの一覧と同じ順に並べる。
  - 業務チェックに要る照会（マスタ・カレンダー定義・DB の状態）は、Service が業務チェックの前にまとめて 1 回だけして、検査の対象（`…Rules` の record）に載せる。ルールの中では照会しない。照会の結果が「ない」ことも業務チェックの違反にし（例：`calendar.exists`）、後のルールはその項目が失敗したら評価しない。
  - 業務チェックのエラーは例外にしない。更新の結果を sealed interface（`…Result`：`Updated`・`Rejected(violations)` など）で返し、呼び出し元は switch で受け分ける。例外は、業務の流れで起こりえない失敗（定義が読めない、DB の失敗など）だけ。
  - API の応答：単項目チェックのエラーは 400、業務チェックのエラーは 422（どちらも Problem Details。`violations` にルールの ID・項目・メッセージ）。
- Service の入出力の model の名前：
  | 種類 | 名前 | 例 |
  |---|---|---|
  | in：更新の指示 | `<動詞><対象>Command` | `UpdateBusinessDateCommand` |
  | in：検索の条件 | `<対象>Criteria` | `FileCriteria` |
  | out：保存しているもの | 業務の名詞 | `BusinessDateRecord`（下の例外） |
  | out：計算・集約したもの | 名詞＋意味の接尾辞（`…Status`・`…Summary`・`…Detail`） | `BusinessDateStatus` |
  - 引数が 2〜3 個の単純な値なら model を作らず引数のまま渡す。項目が増えたとき、画面・API・バッチで同じ指示を組み立てるときに `…Command` を作る。
  - `…Request`・`…Response` は入口の DTO の名前なので使わない。`…Dto`・`…Model`・`…Info`・`…Data`（中身を表さない）、`…Entity`（JPA を使わない）も使わない。
  - 例外：業務日付の保存しているものは `BusinessDateRecord` とする（`BusinessDate` はバッチのコマンドのクラス名で、コマンド名から決まるため）。
- ArchUnit で守る（`LayerArchRules`。app-common と各アプリの ArchitectureTest で検査する）：
  - 入口（Controller・BatchCommand）は MyBatis の Mapper と保存先を直接使わない。
  - `@Transactional` は `…Service` だけに付ける。
  - MapStruct の `@Mapper` の名前は `…Converter`。
  - 共通業務の model（record）は Spring と MyBatis に依存しない。
  - 共通基盤は共通業務に依存しない。直下のパッケージどうしは循環しない。

## 3. 実行可能 WAR とデプロイ可能 WAR（web / api）

- `war` プラグインと Spring Boot プラグインを使い、`Application extends SpringBootServletInitializer` にする。
- 組み込みの Tomcat は `providedRuntime` にする。Spring Boot 4 では `spring-boot-starter-tomcat-runtime`（Tomcat の本体だけ）を使う。`spring-boot-starter-tomcat` は Spring Boot と Spring の本体も連れてくるので、`providedRuntime` に置くとそれらが `WEB-INF/lib` から外れ、外部の Tomcat で起動しなくなる。
- `bootWar` の成果物は、`java -jar` での起動と、外部の Tomcat 11（Servlet 6.1 / Jakarta EE 11）への配置の両方に使える。
- 設定は外から渡す。外部 Tomcat では `spring.config.additional-location` を環境変数などで渡す。
- 外部 Tomcat での確認用に、Tomcat 11 のコンテナを `compose` の任意のプロファイル（`tomcat`）として用意する。画面の素の WAR を `ROOT`、API の実行可能 WAR を `/app-api` に置き、接続先と相対パスは環境変数で上書きする。

## 4. 認証と認可

### 画面（app-web）：SAML

- `spring-security-saml2-service-provider`（`saml2Login` / `saml2Logout`）を使う。
- Keycloak の realm に SAML クライアントを定義する。
  - Assertion Consumer Service の URL：`/login/saml2/sso/keycloak`
  - 署名：あり
  - ロールは属性の mapper で assertion に載せる。
- Spring 側は IdP のメタデータ URL（`.../protocol/saml/descriptor`）を参照する。
- SP の署名鍵は開発用に生成して `config/saml/` に置く（本番の鍵とは分ける）。
- assertion のロール属性を `GrantedAuthority` に変換する。
- 画面は Thymeleaf で作る。

### API（app-api）：OIDC アクセストークン

- `spring-boot-starter-oauth2-resource-server` で JWT を検証する（`issuer-uri` は Keycloak の realm）。状態は持たない（STATELESS）。
- `realm_access.roles` と `resource_access.<client>.roles` を権限に変換する `JwtAuthenticationConverter` を作る。
- realm には、API 自身のクライアントと、動作確認用のクライアント（client credentials などでトークンを取れるもの）を定義する。

## 5. ファイル領域（java-file-space-manager）の組み込み

仕組みが受け持つのは、機能ID（と実行識別名）の束縛だけにする。`FileSpaceManager` の開閉はアプリのコードが書く。
アプリは `FileSpaces`（シングルトンの Bean）を注入し、処理の中で `openManager()` を try-with-resources で開いて閉じる。基盤のユーザーガイドの書き方がそのまま使える。

| 対象 | 機能IDの束縛（仕組みがする） | 機能ID | 実行識別名 |
|---|---|---|---|
| batch | コマンドの実行の間 | コマンド名 | `run-name=` で受け取る（宣言したコマンドだけ） |
| web / api | ハンドラの呼び出しの間 | Controller の `@FunctionId` 注釈 | 束縛しない |

### batch

- java-cli-etude と同じく、コマンドの実行を `ScopedValue.where(FUNCTION_ID, コマンド名)` で包む。
- 実行識別名にも対応する（java-cli-etude と同じ）。
  - `ArgumentSpecBuilder#runName(説明)` で宣言したコマンドだけが `run-name=...` を受け取る。`run-name` は予約した引数名。
  - 指定があれば `.where(RUN_NAME, 値)` も並べて束縛し、`CommandContext#runName()` で値を取れる。
  - 実行領域は `app.file-space.run-spaces`（機能ID・実行識別名・サブパスの組の一覧）で定義する。
- java-cli-etude と違い、`CommandContext#fileSpaceManager()` は持たない（仕組みは `FileSpaceManager` を開かない）。

### web / api

Servlet Filter の段階では、まだハンドラ（Controller のメソッド）が決まっていないため、注釈から機能IDを拾えない。
java-file-space-manager の事例（`examples/spring-boot-sample` の `FunctionIdFilter`）は、URL の接頭辞と機能IDの対応表をフィルタで引く方式を取っている。
このリポジトリでは、ハンドラを呼ぶ部分で束縛する。

- `RequestMappingHandlerAdapter` を継承したクラスを `WebMvcRegistrations` で登録し、`invokeHandlerMethod` を `ScopedValue.where(FUNCTION_ID, 注釈の値).call(...)` で包む。
- 束縛の範囲には、ハンドラのメソッドの実行と、戻り値の書き出し（`@ResponseBody`、`ResponseEntity`）が含まれる。
- 含まれないもの：
  - 画面の描画（Thymeleaf）と `@ExceptionHandler`。
  - 非同期の処理（`StreamingResponseBody`、`DeferredResult` など）。別のスレッドで動き、束縛が届かないので使わない。
- 注釈のないハンドラは、起動時の検査と ArchUnit のルールの両方で見つけ、誤りとする。

URL の接頭辞の方式と比べると、機能IDを Controller の隣に書けて、対応表との食い違いが起きない。その代わり、Spring MVC の拡張点に依存する。

### 使い方

```java
// batch
@Component("ImportOrders")
public class ImportOrders implements BatchCommand {
    private final FileSpaces fileSpaces;
    private final OrderImportService service;

    @Override
    public ExitStatus execute(CommandContext context) {
        try (FileSpaceManager manager = fileSpaces.openManager()) {
            Space own = context.runName().isPresent() ? manager.currentRunSpace() : manager.currentSpace();
            service.importFrom(manager, own.path(context.arguments().getString("file")));
        }
        return ExitStatus.NORMAL;
    }
}

// web / api
@RestController
@FunctionId("FUNC_ORDER_IMPORT")
public class OrderImportController {
    private final FileSpaces fileSpaces;
    private final OrderImportService service;

    @PostMapping("/orders/import")
    public ImportResult upload(@RequestParam MultipartFile file) throws IOException {
        try (FileSpaceManager manager = fileSpaces.openManager()) {
            SpacePath saved = manager.createTempSpace().path(...);   // 一時領域に受け取ってから処理する
            ...
            return service.importFrom(manager, saved);
        }
    }
}
```

- サービスは、開いた `FileSpaceManager` を引数で受け取ってもよいし、サービスの中で `FileSpaces` から開いてもよい（同じ束縛の中なら、どちらでも同じ機能IDで動く）。
- ダウンロードでは、`FileSpaceManager` を閉じる前に応答へ書き終える（try の中で `HttpServletResponse` の出力へ書く、または `byte[]` を返す）。閉じたあとに読む形（開いたストリームを `Resource` で返すなど）にはしない。

### 共通

- `FileSpaces` の Bean は app-common の自動構成が作る（設定は `app.file-space.*`）。
- 基盤の例外は、web / api で HTTP の状態に対応づける（`InvalidSpacePathException` は 400、`SpaceAccessDeniedException` は 403、`SpaceIoException` は 500）。
- アプリのコードは `ScopedValue` を書かない（束縛は仕組みだけがする）。ArchUnit で検査する。
- ArchUnit で「アプリのコードが `java.nio.file.Files` を直接使わない」ことを検査する（基盤の testFixtures のルールを使う）。

## 6. バッチ

### batch-core（java-cli-etude を真似る）

- `java -jar app-batch.jar [--spring.x=y] <command> [name=value ...]`
- `BatchCommand` の Bean 名は PascalCase。引数は `ArgumentSpec` で宣言する。
- 終了コードは正常 0、警告 4、異常 8。組み込みの `help` を持つ。
- 中断（SIGTERM）の扱い、開始と終了のログ（秘密の値はマスク）も同じにする。
- テストの道具（`CliTester` 相当）と ArchUnit のルールを testFixtures で配る。
- まずは最小限を作り直し、必要な機能を少しずつ足す。
- 作り直した範囲（java-cli-etude との違い）：
  - 引数の型は 文字列・整数（int・long）・真偽値・日付・列挙型。制約は min・max・matches と `Argument#withConstraint`。秘密の値（`sensitive()`）と実行識別名（`runName()`）に対応する。
  - 作らなかったもの：`CommandContext#fileSpaceManager()`（5章）、dry-run、リスト・10 進数・日時・文字コードの型。必要になったら足す。
  - 設定の接頭辞は `app.batch.*`（中断を待つ上限 `app.batch.shutdown.grace-period`、既定 10 秒）。
  - testFixtures：`BatchTester`（`CliTester` 相当）と `BatchArchRules`（実行の仕組みに依存しない・`ScopedValue.where` を呼ばない）。

### コマンド `business-date`（業務日付の参照・更新）

```
business-date                                         # 参照（action=show が既定）
business-date action=update date=2026-12-21           # 指定した日付に更新
business-date action=update                           # 実日付に更新
business-date action=update offset=-1                 # 実日付−1（暦日）
business-date action=update offset=1 unit=workday     # 実日付から1営業日後
business-date calendar=osaka ...                      # カレンダーの指定（省略時は標準カレンダー）
```

- `date` と `offset`／`unit` は同時に指定できない（指定すると引数の誤りで 8）。
- 実日付はシステム時計から求める（試験では `Clock` を差し替える）。
- 対象のカレンダーが `managed` 方式でなければエラーにする。
- 更新は `BusinessDateStore` を通して DB に書き込む。
  - 更新前と更新後の日付を出力し、ログに残す。
  - `updated_at`（更新日時）と `updated_by`（バッチ名）も記録する。
- 引数の業務チェック（排他の指定、日付がカレンダーの有効範囲内か）は java-business-validator で書く。

### コマンド `business-calendar`（営業日カレンダーの表示）

```
business-calendar                 # 今年度（業務日付を含む業務年）
business-calendar year=2027       # 年度を指定
business-calendar calendar=osaka
```

- 今年度は `bizcal.year(業務日付)` で求める。年度の範囲は `firstDayOfYear` から `lastDayOfYear`。
- 標準出力に月ごとの表を出し、営業日と休業日、祝日の名前を示す。
- 任意の `output=` を指定すると、ファイル領域へ出力する。

### DB（業務日付の managed）

```sql
CREATE TABLE business_date (
  calendar_id   varchar(64)  PRIMARY KEY,
  business_date date         NOT NULL,
  updated_at    timestamptz  NOT NULL,
  updated_by    varchar(128) NOT NULL
);
```

- `MyBatisBusinessDateStore` は app-common に置き、web / api / batch で共有する。
  - 読むたびに DB を参照する（手元に持たない）。ほかのアプリの更新がすぐに見える。
- DB の読み書きは MyBatis（mybatis-spring-boot-starter）の XML マッパーで書く。Mapper のインタフェースと同じパッケージに同じ名前の XML を置く。
  - 各アプリの Mapper は MyBatis の `@Mapper`（`org.apache.ibatis.annotations.Mapper`）を付け、Spring Boot に自動で探させる（アプリのパッケージの下）。
  - app-common の Mapper（`BusinessDateMapper`）は `@MapperScan` を使わず、自動構成が MyBatis の設定に加える。`@MapperScan` を置くと、アプリの `@Mapper` が自動で探されなくなるため。
- DTO と model の詰め替えは MapStruct で書く（使うモジュールは `etude.mapstruct-conventions` を当てる）。
  - 名前は `…Converter` にする（MyBatis の `…Mapper` と区別するため。注釈は MapStruct の `@Mapper`）。
  - 生成した実装は Spring の Bean になり、コンストラクタで注入する。
  - 写し先の項目に写し漏れがあればコンパイルエラーにする（`unmappedTargetPolicy=ERROR`）。型が違う項目は Converter の default メソッドで変換する。
  - 生成したコードは Error Prone（NullAway を含む）の検査から外す。
  - 例：API の業務日付の応答（`BusinessDateResponse`）は、業務日付の状態（`BusinessDateStatus`）から `BusinessDateResponseConverter` で作る。
- 表と初期データは Flyway で作る。マイグレーションは各アプリの起動時に実行する（Spring Boot の自動構成。止めるときは `spring.flyway.enabled=false`）。

## 7. コンテナ（podman / docker）

`compose/compose.yaml` を1つ用意し、`docker compose` と `podman compose` のどちらでも動くようにする。

- **postgres**：公式イメージ、データは volume。init スクリプトで `appdb` と `keycloakdb` を作る。
- **keycloak**：公式イメージを `start-dev --import-realm` で起動。DB は postgres の `keycloakdb`。realm `etude` の JSON をマウントする。
  - SAML クライアント（web）
  - OIDC クライアント（api、確認用）
  - ロール（`USER`、`ADMIN`）
  - 試験用のユーザー
- ポートは、ほかのプロジェクトとぶつかりにくい値にする：PostgreSQL `15432`、Keycloak `18180`、画面 `18080`、API `18081`。
- 起動手順と、realm を書き出して JSON を更新する手順を README に書く。

## 8. 複雑性のメトリクス

「上限を超えたらビルドを失敗させるもの」と「数値を記録して傾向を見るもの」に分ける。

### 上限の検査（`check` に含め、超えたらビルドの失敗）

Gradle 標準の `pmd` プラグインで PMD 7（Java 25 対応の版）を使い、複雑性に関するルールだけを入れた独自のルールセット（`config/pmd/complexity.xml`）を当てる。対象は本体（main）のコード。

| ルール | 単位 | 報告する値（初期値。この値以上で失敗） | 見るもの |
|---|---|---|---|
| `CognitiveComplexity` | メソッド | 15 | 読み解きにくさ（入れ子の深さを重く数える） |
| `CyclomaticComplexity` | メソッド | 10 | 分岐の数（試験の経路数の目安） |
| `NPathComplexity` | メソッド | 200 | 実行経路の組み合わせの数 |
| `NcssCount` | メソッド／クラス | 60／1500 | 文の数（長すぎるメソッド・クラス） |
| `ExcessiveParameterList` | メソッド | 8 | 引数の多さ |
| `CouplingBetweenObjects` | クラス | 20 | 依存する型の数（結合度） |
| `GodClass` | クラス | （PMD の既定） | 大きく、凝集度が低く、他のデータを多く使うクラス |

- 上限は初期値で、作りながら見直す。例外は理由を書いた `@SuppressWarnings("PMD.…")` だけで認める。
- 報告は HTML と XML で `build/reports/pmd/` に出す。

### 数値の記録（ビルドは失敗させない）

- **メソッド・クラスごとの循環的複雑度**：JaCoCo の報告に含まれる `COMPLEXITY` のカウンタ（追加の道具は要らない）。
- **パッケージ間の依存のメトリクス**：ArchUnit の `ArchitectureMetrics` で、各モジュールのパッケージについて求めて `build/reports/metrics/architecture.md` に書き出す（書き出しの道具は Spring に依存しない `test-support` モジュールに置く）。
  - Robert C. Martin のメトリクス（Ca・Ce・不安定度 I・抽象度 A・主系列からの距離 D）
  - Lakos のメトリクス（CCD・ACD など）
  - 可視性のメトリクス
- 任意：java-feature-scale-analyzer で、機能（画面・API・コマンド）ごとのコードの規模を測る。

## 9. 進め方（フェーズ）

| # | フェーズ | 主な成果物 | 完了の条件 |
|---|---|---|---|
| 0 | 土台 | submodule ×3、settings・バージョンカタログ・`build-logic`（静的検査・PMD・メトリクスの設定を含む）、CI | 空のモジュールで `./gradlew build` が通る |
| 1 | コンテナ | `compose.yaml`、DB の init、realm の JSON | `compose up` で両方が起動し、Keycloak に試験用のユーザーでログインできる |
| 2 | app-common | Flyway、`MyBatisBusinessDateStore`、Bizcal とファイル領域の自動構成、カレンダー定義の例 | Testcontainers（PostgreSQL）で store の試験が通る |
| 3 | batch-core | java-cli-etude の仕組みの作り直し（最小限） | CliTester 相当の試験が通る |
| 4 | app-batch | `business-date`、`business-calendar` | 引数の組み合わせと終了コードの試験が通り、実際の DB で参照と更新ができる |
| 5 | app-api | Resource Server、業務日付の参照 API などの例、業務チェックのエラー応答（RFC 9457 Problem Details） | MockMvc の `jwt()` を使う試験が通り、実際の Keycloak のトークンで 200 / 401 / 403 になる |
| 6 | app-web | SAML ログインとログアウト、トップ画面（業務日付を表示）、業務チェックのエラー表示、ファイルのアップロードとダウンロードの例 | `saml2Login()` のモックを使う試験が通り、実際の Keycloak でログインできる |
| 7 | WAR の確認と文書 | `java -jar` と外部 Tomcat 11 の両方での起動確認、README、docs | どちらの方式でも web / api が動く |

batch は web と API に依存しないので、早い段階で通しの動作（DB、カレンダー、ファイル領域）を確かめられる。そのため 3〜4 を先に置く。

## 10. 決めたこと（作りながら）

- 業務日付の保存先は手元に持たない（キャッシュしない）。
- マイグレーションは各アプリの起動時に実行する。
- `BusinessDateStore` の更新者（`updated_by`）の既定値はアプリ名（`spring.application.name`）。バッチは自分の名前を渡して保存する。
- `Bizcal` が答えない事柄（managed 方式か、休日の名前）は、同じ定義の供給元を読む `CalendarCatalog` が答える。
- 業務日付の参照と更新は、app-common の `BusinessDateService` で画面・API・バッチが共有する。更新は `UpdateBusinessDateCommand` を受け、`UpdateBusinessDateResult` を返す（業務チェック：`calendar.exists`・`calendar.managed`・`date.coverage`）。バッチは指定の形（action・offset・unit）が違うので、その確認は自分の業務チェックで先にする。
- OpenSAML は Maven Central になく、Shibboleth のリポジトリから取る（`settings.gradle.kts` で OpenSAML とその依存だけに限る）。
- 画面の AuthnRequest は、Keycloak のメタデータに従って POST binding で送る（SP が署名する）。
