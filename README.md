# java-app-etude

Spring Boot で、画面・API・バッチから成るアプリ一式の枠組みを作る習作です。計画は [docs/plan.md](docs/plan.md) にあります。

## 構成

| モジュール | 内容 |
|---|---|
| `app-common` | 画面・API・バッチで共有する部品。共通基盤（`cherry.etude.app.core`：機能ID・ファイル領域・業務カレンダー）と共通業務（`cherry.etude.app.common`：業務日付など） |
| `batch-core` | バッチの仕組み（[java-cli-etude](https://github.com/agwlvssainokuni/java-cli-etude) を真似て作り直す） |
| `app-batch` | バッチのアプリ（実行可能 JAR） |
| `app-web` | 画面のアプリ（WAR。Keycloak と SAML 連携） |
| `app-api` | API のアプリ（WAR。Keycloak の OIDC アクセストークンで認可） |
| `test-support` | 試験だけで使う道具（アーキテクチャのメトリクスの書き出し） |
| `build-logic` | 共通のビルド設定（convention plugin） |

部品のライブラリは git submodule（`vendor/`）に置き、Gradle の複合ビルド（`includeBuild`）で取り込みます。

- [java-file-space-manager](https://github.com/agwlvssainokuni/java-file-space-manager)：ファイル操作
- [java-business-validator](https://github.com/agwlvssainokuni/java-business-validator)：業務観点のバリデーション
- [java-business-calendar](https://github.com/agwlvssainokuni/java-business-calendar)：業務カレンダー

## ビルド

Java 25 が必要です。

```sh
git submodule update --init
./gradlew build
```

| 成果物 | 内容 |
|---|---|
| `app-batch/build/libs/app-batch.jar` | バッチ（`java -jar` で実行） |
| `app-web/build/libs/app-web.war`・`app-api/build/libs/app-api.war` | 実行可能 WAR（`java -jar` で起動）。外部の Tomcat 11 にも置ける |
| `app-web/build/libs/app-web-plain.war`・`app-api/build/libs/app-api-plain.war` | 外部の Tomcat に置く専用の WAR（組み込みの Tomcat を含まない） |

`./gradlew build` は次の検査も行います（`check`）。

- Error Prone と NullAway（JSpecify の `@NullMarked`）。警告もビルドの失敗にする（`-Xlint:all -Werror`）
- Spotless：ライセンスヘッダの確認（付けるときは `./gradlew spotlessApply`）
- PMD：複雑性の上限（`config/pmd/complexity.xml`）。報告は `*/build/reports/pmd/`
- JaCoCo：カバレッジと循環的複雑度の報告（`*/build/reports/jacoco/`）。下限は設けない
- ArchUnit：依存の規則（ファイル API を直接使わない、ハンドラに機能IDがある、など）の検査と、パッケージ間の依存のメトリクスの報告（`*/build/reports/metrics/architecture.md`）

DB を使う試験は、Testcontainers で PostgreSQL のコンテナを起動します。Docker が見つからなければ、その試験は飛ばされます（失敗にはなりません）。
colima のように Docker の socket が既定の場所（`/var/run/docker.sock`）にない環境では、環境変数を設定します。

```sh
# colima の例
export DOCKER_HOST=unix://$HOME/.colima/default/docker.sock
export TESTCONTAINERS_DOCKER_SOCKET_OVERRIDE=/var/run/docker.sock
```

## 設定

各アプリの `src/main/resources/application.yml` に、開発用のコンテナにつなぐ設定を書いています。相対パスはリポジトリのルートを起点とするので、アプリはルートで起動します（`bootRun` もルートで動かします）。

| 設定 | 内容 | 既定値 |
|---|---|---|
| `spring.datasource.*` | DB（PostgreSQL）。表は各アプリの起動時に Flyway が作る（`app-common/src/main/resources/db/migration`） | `localhost:15432/appdb` |
| `app.bizcal.definition-dir` | 業務カレンダーの定義（[config/bizcal](config/bizcal/README.md)） | `config/bizcal` |
| `app.bizcal.default-calendar` | 標準カレンダー | `etude` |
| `app.file-space.base-directory` | ファイル領域の基底ディレクトリ（存在していなければならない） | `var/data` |
| `app.file-space.spaces.<機能ID>` | 機能ID領域のサブパス | なし |

## バッチ

```sh
java -jar app-batch/build/libs/app-batch.jar [--spring.prop=value ...] <command> [name=value ...]
```

リポジトリのルートで実行します（設定の相対パスのため）。終了コードは 正常 `0`・警告 `4`・異常 `8` です。`help` で一覧を、`help <command>` で引数を出します。

### business-date：業務日付の参照・更新

```sh
java -jar app-batch/build/libs/app-batch.jar business-date                                    # 参照
java -jar app-batch/build/libs/app-batch.jar business-date action=update date=2027-01-04      # 指定した日付に更新
java -jar app-batch/build/libs/app-batch.jar business-date action=update                      # 実日付に更新
java -jar app-batch/build/libs/app-batch.jar business-date action=update offset=-1            # 実日付の前日
java -jar app-batch/build/libs/app-batch.jar business-date action=update offset=1 unit=workday   # 実日付の翌営業日
```

| 引数 | 内容 |
|---|---|
| `action` | `show`（参照。既定）または `update`（更新） |
| `calendar` | カレンダーの ID（省略時は標準カレンダー `etude`） |
| `date` | 更新する日付（`yyyy-MM-dd`） |
| `offset` | 実日付からのずれ（-366〜366）。`date` とは同時に指定できない |
| `unit` | `offset` の単位。`day`（暦日。既定）または `workday`（営業日。正なら実日付より後の n 番目の営業日、負なら前の n 番目、0 なら実日付か翌営業日） |

更新できるのは、業務日付を DB で管理する（managed の）カレンダーだけです。実日付はカレンダーのタイムゾーンで求めます。
動作確認では `--app.clock.fixed=2026-12-21T09:00:00+09:00` で時計を止められます。

### business-calendar：営業日カレンダーの表示

```sh
java -jar app-batch/build/libs/app-batch.jar business-calendar                      # 今年度（業務日付を含む業務年）
java -jar app-batch/build/libs/app-batch.jar business-calendar year=2027            # 2027 年度
java -jar app-batch/build/libs/app-batch.jar business-calendar output=fy.txt        # ファイル領域にも書き出す
```

| 引数 | 内容 |
|---|---|
| `year` | 年度（省略時は業務日付を含む年度） |
| `calendar` | カレンダーの ID（省略時は標準カレンダー） |
| `output` | 書き出すファイル（機能ID領域 `app.file-space.spaces.business-calendar` からの相対パス） |

## 画面

```sh
java -jar app-web/build/libs/app-web.war     # http://localhost:18080（リポジトリのルートで起動する）
```

ログインは Keycloak（realm `etude`）と SAML で連携します。開くと Keycloak のログイン画面へ送られ、`user1` / `password`（ロール `USER`）か `admin1` / `password`（`USER`・`ADMIN`）でログインします。起動時に Keycloak の IdP のメタデータを読むので、先に開発用のコンテナを起動しておきます。

| 画面 | ロール | 内容 |
|---|---|---|
| `/` | ログインした利用者 | 業務日付と、その営業日・業務年月・業務年 |
| `/business-calendar?year=` | ログインした利用者 | 業務年 1 年分の営業日カレンダー（既定は今年度） |
| `/business-date` | `ADMIN` | 業務日付の変更。業務チェックのエラーは画面に出す |
| `/files` | ログインした利用者 | ファイルのアップロード（.txt・.csv）とダウンロード。機能ID領域 `web-files` の `uploads/` に置く |

- ログアウト（画面右上）は、Keycloak とのシングルログアウトをしてから `/logged-out` を出します。
- ロールは assertion の属性 `Role`（Keycloak の realm のロール）から読みます。
- SP のメタデータは `/saml2/metadata/keycloak`、SP の entityID は `http://localhost:18080/saml2/service-provider-metadata/keycloak` です。
- SP の署名鍵は開発用（`config/saml/sp-signing.{key,crt}`）です。本番では別の鍵を設定で指定します。

## API

```sh
java -jar app-api/build/libs/app-api.war     # http://localhost:18081（リポジトリのルートで起動する）
```

Keycloak（realm `etude`）が発行したアクセストークン（`aud` に `etude-api`）を `Authorization: Bearer` で渡します。ロールは `realm_access.roles` と `resource_access.etude-api.roles` から読みます。

| メソッド・パス | ロール | 内容 |
|---|---|---|
| `GET /api/business-date?calendar=` | `USER` | 業務日付と、その営業日・業務年月・業務年 |
| `PUT /api/business-date` | `ADMIN` | 業務日付の更新（本文 `{"calendar": "...", "date": "yyyy-MM-dd"}`。`calendar` は省略可） |
| `GET /api/business-calendar?year=&calendar=` | `USER` | 業務年 1 年分の営業日カレンダー（既定は今年度） |

エラーは Problem Details（RFC 9457）で返します。単項目チェックのエラーは 400、業務チェックのエラーは 422 で、どちらも `violations` に違反（ルールの ID・項目・メッセージ）を入れます。

```sh
TOKEN=$(curl -s -d grant_type=password -d client_id=etude-api-tester -d client_secret=etude-api-tester-secret \
             -d username=user1 -d password=password \
             http://localhost:18180/realms/etude/protocol/openid-connect/token | jq -r .access_token)
curl -H "Authorization: Bearer $TOKEN" http://localhost:18081/api/business-date
```

画面・API のハンドラには、機能ID（`@FunctionId`）をクラスかメソッドに付けます。ハンドラを呼ぶ間、仕組み（app-common の `FunctionIdHandlerAdapter`）が基盤の機能IDに束縛します。付け忘れたハンドラがあると起動に失敗します。

## 外部の Tomcat に置く

画面・API の WAR は、外部の Tomcat 11（Servlet 6.1 / Jakarta EE 11）にも置けます。`*.war`（実行可能 WAR）も `*-plain.war`（組み込みの Tomcat を含まない WAR）も置けます。

開発用のコンテナには、確認用の Tomcat（プロファイル `tomcat`）があります。画面の素の WAR を `ROOT` に、API の実行可能 WAR を `/app-api` に置きます。

```sh
./gradlew assemble
docker compose -f compose/compose.yaml --profile tomcat up -d
# 画面：http://localhost:18080/　API：http://localhost:18080/app-api/api/business-date
```

外部の Tomcat では、作業ディレクトリが リポジトリのルートでないので、相対パスの設定（`app.bizcal.definition-dir`・`app.file-space.base-directory`・SP の署名鍵）や接続先を、環境変数や `spring.config.additional-location` で上書きします。`compose/compose.yaml` の `tomcat` の `environment` が例です。

## 開発用のコンテナ（PostgreSQL・Keycloak）

`compose/compose.yaml` を、docker compose と podman compose のどちらでも動かせます。

```sh
docker compose -f compose/compose.yaml up -d     # podman なら podman compose -f compose/compose.yaml up -d
docker compose -f compose/compose.yaml down      # 止める（データは volume に残る）
docker compose -f compose/compose.yaml down -v   # データも消す（次の起動で DB と realm を作り直す）
```

ポートは、ほかのプロジェクトとぶつかりにくい値にしています。

| 対象 | URL・接続先 | 変える環境変数 |
|---|---|---|
| PostgreSQL | `localhost:15432`（DB `appdb`、利用者 `app` / `app`） | `ETUDE_PG_PORT` |
| Keycloak | `http://localhost:18180`（管理コンソールは `admin` / `admin`） | `ETUDE_KC_PORT` |
| 画面（app-web） | `http://localhost:18080`（SAML の設定がこの URL を前提にする） | — |
| API（app-api） | `http://localhost:18081` | — |

Keycloak の realm `etude` は、初回の起動で `compose/keycloak/etude-realm.json` から取り込みます（すでにあれば取り込みません）。
パスワードと鍵はすべて開発用の値です。

| 種類 | 名前 | 内容 |
|---|---|---|
| ロール | `USER`・`ADMIN` | realm のロール |
| 利用者 | `user1` / `password` | `USER` |
| 利用者 | `admin1` / `password` | `USER`・`ADMIN` |
| SAML クライアント | `http://localhost:18080/saml2/service-provider-metadata/keycloak` | 画面の SP。ロールは属性 `Role` で渡す。SP の署名鍵は `config/saml/sp-signing.{key,crt}` |
| OIDC クライアント | `etude-api` | API。アクセストークンの `aud` |
| OIDC クライアント | `etude-api-tester` / `etude-api-tester-secret` | API の動作確認用。client credentials（ロール `USER`）と password grant でトークンを取れる |

```sh
# API の動作確認用のトークンを取る
curl -s -d grant_type=password -d client_id=etude-api-tester -d client_secret=etude-api-tester-secret \
     -d username=user1 -d password=password \
     http://localhost:18180/realms/etude/protocol/openid-connect/token
```

realm を管理コンソールで変えたあと、定義のファイルに戻すには、コンテナの中で書き出します。

```sh
docker compose -f compose/compose.yaml exec keycloak \
    /opt/keycloak/bin/kc.sh export --realm etude --users realm_file --dir /tmp/export
docker compose -f compose/compose.yaml cp keycloak:/tmp/export/etude-realm.json compose/keycloak/etude-realm.json
```
