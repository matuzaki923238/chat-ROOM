#!/bin/bash
# Mac用：このファイルをダブルクリックすると、アプリを起動してブラウザで開く
# 止めるときは、開いたターミナルで control + C を押す（またはウィンドウを閉じる）

# このファイルが置いてあるフォルダ（プロジェクトのフォルダ）に移動する
cd "$(dirname "$0")"

URL="http://localhost:8080"

# すでに起動しているときは、ブラウザで開くだけにする（2つ目を起動するとエラーになるため）
if curl -s -o /dev/null "$URL/login"; then
  echo "アプリはすでに起動しています。ブラウザで開きます。"
  open "$URL"
  exit 0
fi

echo "アプリを起動しています。少し待つとブラウザが開きます…"

# 裏で「起動が終わるまで1秒ごとに確かめて、終わったらブラウザを開く」を動かしておく（最大2分）
(
  for i in $(seq 1 120); do
    if curl -s -o /dev/null "$URL/login"; then
      open "$URL"
      exit 0
    fi
    sleep 1
  done
) &

# アプリを起動する（止めるまでここで動き続ける）
./mvnw spring-boot:run
