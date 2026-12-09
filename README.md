# fullstack-lab-api

学習用のタスク管理アプリ [fullstack-lab](https://github.com/ht-0328/fullstack-lab) の中で、タスクのデータを管理する API です。

- 機能: タスクの登録、一覧、詳細、完了
- 言語とフレームワーク: Kotlin、Spring Boot
- 呼び出し元: fullstack-lab では、BFF（画面専用のサーバー側 API。[fullstack-lab-web](https://github.com/ht-0328/fullstack-lab-web) にある）が呼ぶ。ブラウザは直接呼ばず、BFF を通す
- DB: PostgreSQL
- 外部 API: カレンダー API（期限日が祝日か営業日かを答える）
- 認証と認可: 行わない。この API は、呼び出し元を確かめない。fullstack-lab では、BFF が認証と認可を済ませてから呼ぶ
- 外部公開: fullstack-lab ではしない。入口の Nginx が `/api/` へのリクエストを転送しない
- サブモジュール: fullstack-lab の `api/`

```
ブラウザ ─▶ Nginx ─▶ BFF ─▶ API（このリポジトリ）─┬─▶ PostgreSQL
                                                └─▶ 外部のカレンダー API
```

全体の構成と起動の手順は、[fullstack-lab の README](https://github.com/ht-0328/fullstack-lab#readme) にあります。

## エンドポイント

リクエストとレスポンスの項目は、[openapi/api.yaml](openapi/api.yaml) にあります。

| 機能 | メソッドとパス | 説明 |
|---|---|---|
| タスクの登録 | `POST /api/tasks` | タイトル、説明、期限日を受け取り、新しいタスクを登録する。登録したタスクを返す |
| タスクの一覧取得 | `GET /api/tasks` | 登録済みのタスクを、新しい順に返す。`ownerId` を指定すると、その利用者が登録したタスクだけを返す |
| タスクの詳細取得 | `GET /api/tasks/{id}` | ID で指定したタスクを返す |
| 期限日の補足情報の取得 | `GET /api/tasks/{id}/due-date-info` | ID で指定したタスクの期限日が、営業日か祝日かを返す。祝日なら祝日の名前も返す。外部のカレンダー API に問い合わせて調べる |
| タスクの完了 | `POST /api/tasks/{id}/completion` | ID で指定したタスクを完了にし、完了日時を記録する。完了済みのタスクは変更しない |

## フォルダ構成

```
api/
├── openapi/api.yaml                      # OpenAPI の仕様
├── src/main/kotlin/                      # API の実装（手で書くコード）
├── src/generated/                        # 仕様から生成したコード（手で直さない）
├── src/main/resources/db/migration/      # DB のテーブルを作成・変更する SQL
├── src/test/                             # 単体テスト
├── client/                               # この API を呼ぶためのライブラリ api-client
├── karate/                               # API テスト
├── wiremock/                             # 外部のカレンダー API のスタブの定義
├── compose.test.yaml                     # API テスト用の Compose の定義
├── Dockerfile                            # API のイメージ。単体テストもここで動かす
└── build.gradle.kts、gradle.properties   # ビルドの設定と、API のバージョン
```

- **マイグレーション**: `db/migration/` の SQL は、Flyway（バージョンを付けた SQL ファイルで、DB のテーブルを作成・変更するツール）が、API の起動時に番号の順に実行します。
- **表の変更**: 既にあるファイルは直しません。次の番号のファイルを足します。
- **外部のカレンダー API**: 実物はありません。WireMock（決めておいたレスポンスを返す、テスト用の HTTP サーバー）が代わりにレスポンスを返します。レスポンスの定義は [wiremock/mappings/](wiremock/mappings/) にあります。

## OpenAPI の仕様と生成コード

- [openapi/api.yaml](openapi/api.yaml) は、リクエストとレスポンスの形式を書いた OpenAPI の仕様です。
- fullstack-lab では、この仕様を「契約」とも呼びます。
- 仕様から、次の 2 つのコードを生成します。

| 生成物 | 出力先 | 説明 |
|---|---|---|
| サーバー側のコード | `src/generated` | リクエストを受け取るクラスのインターフェースと、リクエストとレスポンスのクラス。[TaskController](src/main/kotlin/com/example/fullstacklab/api/task/TaskController.kt) が、このインターフェースを実装する |
| `api-client` | `client/src/generated` | この API を呼ぶためのライブラリ（API クライアント） |

- 生成したコードは git に入れます。手では直しません。
- 生成し忘れと手での修正は、`docker build --target test .` が見つけます（[Dockerfile](Dockerfile) の `check-generated` ステージ）。

## API クライアント `api-client`

- この API を呼ぶときは、`api-client` を使います。HTTP のリクエストを自分で組み立てずに、関数の呼び出しで API を呼べます。
- `api-client` は Kotlin のライブラリで、仕様から生成します。
- 呼び出しに使うクラスは [TasksApi](client/src/generated/kotlin/com/example/fullstacklab/apiclient/apis/TasksApi.kt) です。
- fullstack-lab では、BFF が使っています。

### 依存の追加

呼ぶ側の `build.gradle.kts` に、次の 1 行を足します。

```kotlin
implementation("com.example.fullstacklab:api-client:<バージョン>")
```

- バージョンは、この API のバージョンと同じです（[gradle.properties](gradle.properties) の `version`）。
- 取得元は、`api-client` を publish した Maven リポジトリです。

### publish

- publish は、`api-client` を Maven リポジトリ（Java と Kotlin のライブラリの置き場）に登録することです。呼ぶ側は、そこから取得します。
- publish 済みのバージョンは上書きしません。API を変えたら、バージョンを上げます。
- main にマージすると、CI が GitHub Packages（GitHub が提供するライブラリの置き場）へ publish します。テストが通ったときだけです。同じバージョンが publish 済みなら、何もしません。

手元で publish するコマンドは、次のとおりです。

```bash
./gradlew :client:publish
```

- ホストに JDK が無いときは、fullstack-lab の `./scripts/publish-clients.sh` を使います。
- publish 先は、次の環境変数で決まります。

| 環境変数 | 説明 | 既定値 |
|---|---|---|
| `MAVEN_REPO_PUBLISH_URL` | publish 先の Maven リポジトリの URL | `http://localhost:8081/releases`（fullstack-lab がローカルで起動する Maven リポジトリ Reposilite） |
| `MAVEN_REPO_USER`、`MAVEN_REPO_PASSWORD` | publish 先の資格情報 | 空 |

## API の変更手順

1. [openapi/api.yaml](openapi/api.yaml) を直します。
2. バージョンを上げます。次の 2 か所を同じ値にします。値が違うと publish が失敗します。
   - [openapi/api.yaml](openapi/api.yaml) の `info.version`
   - [gradle.properties](gradle.properties) の `version`
3. `./gradlew generate` でコードを生成し直します。ホストに JDK が無いときは、fullstack-lab の `./scripts/generate.sh` を使います。
4. 実装とテストを直します。
5. 生成したコードも同じコミットに含めて、PR を出します。
6. PR を main にマージします。CI が、新しいバージョンの `api-client` を publish します。
7. この API を呼ぶ側で、`api-client` のバージョンを上げます。fullstack-lab では、`web` リポジトリの `bff/gradle.properties` にある `apiClientVersion` です。

## テスト

テストは 2 種類です。どちらも Docker の中で動きます。ホストに JDK は要りません。

| 種類 | コマンド | 確認内容 |
|---|---|---|
| 単体テスト | `docker build --target test .` | 生成したコードが仕様と一致すること。外部のカレンダー API の呼び出し（[CalendarClientTest](src/test/kotlin/com/example/fullstacklab/api/calendar/CalendarClientTest.kt)） |
| API テスト | `docker compose -f compose.test.yaml build && docker compose -f compose.test.yaml run --rm karate` | 起動した API が、仕様どおりのレスポンスを返すこと（[tasks.feature](karate/features/tasks.feature)） |

- **API テストのツール**: Karate（HTTP の API をテストするツール）です。
- **API テストの構成**: [compose.test.yaml](compose.test.yaml) が、API、PostgreSQL、WireMock だけを起動します。他のリポジトリは要りません。
- **API テストの停止と削除**: `docker compose -f compose.test.yaml down -v`
- **全体構成での実行**: fullstack-lab の `./scripts/api-test.sh` を使います。
- **CI**: PR と main への push で、この 2 種類を実行します（[.github/workflows/ci.yml](.github/workflows/ci.yml)）。

## 設計の文書

- エンドポイントごとの処理内容、エラーレスポンス、DB のテーブル: fullstack-lab の [docs/design/api/](https://github.com/ht-0328/fullstack-lab/blob/main/docs/design/api/README.md)
