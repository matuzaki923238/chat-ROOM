# データベース（SQLite）

利用者・メッセージ・友だちなどのデータは、**SQLite** というデータベースに保存しています。
SQLiteは、データベース全体が **1つのファイル**（`data/app.sqlite3`）になっていて、別にサーバーを用意しなくても使えます。

## つながり方

```mermaid
flowchart LR
    A["コントローラ<br>（TalkController など）"] --> B["Repository<br>（MessageRepository など）"]
    B --> C["JPA（Hibernate）<br>SQLを組み立てる"]
    C --> D["sqlite-jdbc<br>JavaとSQLiteをつなぐ"]
    D --> E[("data/app.sqlite3")]
```

コントローラや Repository は、データベースの種類を知りません。そのため、H2からSQLiteに変えても、画面や検索の処理は書き換えずに済みました。

## テーブル

```mermaid
erDiagram
    users ||--o{ messages : "送る・受け取る"
    users ||--o{ friendships : "追加する・される"
    users ||--o{ talk_reads : "どこまで読んだか"
    users ||--o{ talk_deletions : "トークの削除"
```

| テーブル | 1行の意味 |
|---|---|
| `users` | 利用者1人 |
| `messages` | メッセージ1通 |
| `friendships` | 「だれが、だれを友だちに追加したか」 |
| `talk_reads` | 「だれが、だれとのトークを、いつまで読んだか」 |
| `talk_deletions` | 「だれが、だれとのトークを、いつ削除したか」 |

## ファイルの対応

| ファイル | 役割 |
|---|---|
| `pom.xml` | `sqlite-jdbc`（つなぐ部品）と `hibernate-community-dialects`（SQLiteのSQLの書き方）を追加 |
| `application.properties` | つなぐ先のファイルと、SQLiteの設定 |
| `schema.sql` | テーブルの形。起動時に実行し、無ければ作る |
| `MessageAppApplication.java` | 起動時に `data` フォルダを作る |

## 工夫したところ（質問されやすいところ）

| 工夫 | 理由 |
|---|---|
| テーブルの形を `schema.sql` に自分で書く | JPAの自動作成にまかせると、SQLiteでは「同じ友だちを2回追加できない」「いない利用者を入れられない」という決まりが付かなかったため |
| `foreign_keys=on` を指定する | SQLiteは、指定しないと「いない利用者の番号」でも保存できてしまう |
| データベースへの接続を1本にする | SQLiteに同時に書き込めるのは1つだけ。順番に処理して「database is locked」というエラーを防ぐ |
| `date_class=text` を指定する | 日時が「2026-12-10 15:26:14.370」のような読める形で保存され、中身を見たときにわかりやすい |
| `data` フォルダを起動時に作る | SQLiteはフォルダを作らないので、初めて起動するPCで失敗してしまう |

## 中身を見る

- **Mac**：プロジェクトのフォルダで、次を実行する（`sqlite3` は最初から入っている）

  ```bash
  sqlite3 -header -column data/app.sqlite3 "select id, name, email from users;"
  ```

- **Windows・Mac共通**：無料のアプリ「DB Browser for SQLite」で `data/app.sqlite3` を開く

アプリを動かしたままでも見るのは大丈夫です。書き換えるときは、アプリを止めてからにします。

## 今の制限（これからの課題）

- 同時に書き込めるのは1つだけなので、とても多くの人が同時に使うサービスには向かない。大きくするときは PostgreSQL などに変える
- `data/` はGitHubに送らないので、データは各自のPCの中だけにある。初めて起動するとテスト用の3人だけが登録される
- `schema.sql` は「無ければ作る」だけ。あとから決まり（重複禁止など）を変えても、すでにあるテーブルには反映されない
