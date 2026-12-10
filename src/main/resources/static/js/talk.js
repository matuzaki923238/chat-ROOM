// トーク画面の動き
//   1. 開いたときに、いちばん新しいメッセージ（いちばん下）まで自動でスクロールする
//   2. Enter で送信、Shift + Enter で改行
//   3. 3秒ごとに新しいメッセージが来ていないか確かめて、来ていたら表示する
(function () {
  const box = document.getElementById("messages");
  const form = document.querySelector(".talk__form");
  if (!box || !form) return;
  const textarea = form.querySelector("textarea");

  // 1. いちばん下までスクロール
  function scrollToBottom() {
    box.scrollTop = box.scrollHeight;
  }
  scrollToBottom();

  // 2. Enter で送信。ただし日本語の変換中（isComposing）の Enter は、変換の確定なので送信しない
  textarea.addEventListener("keydown", function (e) {
    if (e.key === "Enter" && !e.shiftKey && !e.isComposing) {
      e.preventDefault();
      if (textarea.value.trim() !== "") {
        form.requestSubmit();
      }
    }
  });

  // 3. 新しいメッセージの確認（ポーリング）
  //    同じ画面をこっそり読み込み直し、メッセージ部分（id="messages"）だけを入れ替える。
  //    入力欄はそのままなので、打っている途中の文字は消えない
  setInterval(async function () {
    try {
      const res = await fetch(location.href);
      if (!res.ok || res.redirected) return; // ログアウトされた場合などは何もしない
      const doc = new DOMParser().parseFromString(await res.text(), "text/html");
      const latest = doc.getElementById("messages");
      if (!latest || latest.innerHTML === box.innerHTML) return; // 変化なし

      // 下の方を見ていたときだけ、新しいメッセージまでスクロールする
      // （上にさかのぼって読んでいる途中なら、勝手に動かさない）
      const nearBottom = box.scrollHeight - box.scrollTop - box.clientHeight < 40;
      box.innerHTML = latest.innerHTML;
      if (nearBottom) scrollToBottom();
    } catch (err) {
      // 通信が一時的に失敗しても、次の3秒後にまた試す
    }
  }, 3000);
})();
