# カレンダー定義

設定 `app.bizcal.definition-dir` が指すディレクトリです。書式は [java-business-calendar のユーザーガイド](../../vendor/java-business-calendar/docs/user-guide.md) のとおりです。

| ファイル | 内容 |
|---|---|
| `calendars/etude.yml` | 標準カレンダー（managed、月末締め、4 月始まり）。業務日付は DB の表 `business_date` |
| `calendars/jp-standard.yml` | 時計で業務日付を決めるカレンダー（clock）。java-business-calendar の例を写したもの |
| `holiday-sets/jp-national.yml` | 日本の国民の祝日・休日（2020〜2050 年）。java-business-calendar の例を写したもの |
| `holiday-sets/jp-year-end.yml` | 年末年始休暇。java-business-calendar の例を写したもの |
