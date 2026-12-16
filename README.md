# メッセージアプリ

チームで制作している、LINEのようなメッセージアプリです。Java（Spring Boot）で作っています。

## 動かし方

**必要なもの:** Java 17以上（JDK）

### かんたんな方法（ダブルクリック）

| パソコン | ダブルクリックするファイル |
|---|---|
| Mac | `起動.command` |
| Windows | `起動.bat` |

アプリが起動し、準備ができるとブラウザで `http://localhost:8080` が自動で開きます。
止めるときは、開いた黒い画面（ターミナル）で `control` + `C`（Windowsは `Ctrl` + `C`）を押すか、画面を閉じます。
すでに起動しているときにダブルクリックすると、ブラウザで開くだけになります。

### コマンドで起動する方法

```bash
./mvnw spring-boot:run
```

起動したら、ブラウザで `http://localhost:8080` を開きます。

### テスト用の利用者

| メールアドレス | パスワード |
|---|---|
| `student1@example.com` | `Student1Pass!` |
| `student2@example.com` | `Student2Pass!` |
| `student3@example.com` | `Student3Pass!` |

開発中だけのアカウントです。パスワードは実際に使うものに近づけ、8文字以上で大文字・小文字・数字・記号を混ぜています。

CSSやHTMLを書き換えたときは、アプリを止めてから起動し直すと反映されます。

## フォルダ構成

| 場所 | 内容 |
|---|---|
| `src/main/java/com/example/messageapp/` | Javaのプログラム（ログインの仕組み、画面の処理） |
| `src/main/resources/templates/` | 画面（Thymeleafのテンプレート） |
| `src/main/resources/static/css/` | 見た目（デザイン） |
| `src/main/resources/application.properties` | データベースなどの設定 |
| `pom.xml` | 使う部品（ライブラリ）の一覧 |
| `docs/` | 設計図と解説 |

## 資料

- [画面遷移図](docs/画面遷移図.md)
- [ログイン機能（Java）の解説](docs/ログイン機能（Java）.md)
- [ホーム画面](docs/ホーム画面.md)
- [ユーザー名の変更](docs/ユーザー名の変更.md)
- [パスワードの変更](docs/パスワードの変更.md)
- [友だち追加](docs/友だち追加.md)
- [トーク画面](docs/トーク画面.md)
- [通知画面](docs/通知画面.md)
- [データベース（SQLite）](docs/データベース（SQLite）.md)
- [中間発表の原稿](docs/中間発表.md)

## 作業の進め方

1. 作業前に最新版を取り込む（Pull）
2. `main` を直接変えず、作業用のブランチを作る
3. 変更をコミットしてプッシュし、プルリクエストを出す
4. メンバーに確認してもらってから `main` に取り込む
