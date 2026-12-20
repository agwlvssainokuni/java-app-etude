# java-app-etude

Spring Boot で、画面・API・バッチから成るアプリ一式の枠組みを作る習作です。計画は [docs/plan.md](docs/plan.md) にあります。

## 構成

| モジュール | 内容 |
|---|---|
| `app-common` | 画面・API・バッチで共有する部品（ファイル領域・業務カレンダー・業務日付の保存先・DB） |
| `batch-core` | バッチの仕組み（[java-cli-etude](https://github.com/agwlvssainokuni/java-cli-etude) を真似て作り直す） |
| `app-batch` | バッチのアプリ（実行可能 JAR） |
| `app-web` | 画面のアプリ（WAR。Keycloak と SAML 連携） |
| `app-api` | API のアプリ（WAR。Keycloak の OIDC アクセストークンで認可） |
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
