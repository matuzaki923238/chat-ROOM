// トーク画面の動き
//   1. 開いたときに、いちばん新しいメッセージ（いちばん下）まで自動でスクロールする
//   2. Enter で送信、Shift + Enter で改行
//   3. 吹き出しを押すと「コピー」「送信取消」のボタンを出す。「コピー」で本文をコピーする
//      「送信取消」は押したときに確認を出す
//   4. 3秒ごとに新しいメッセージが来ていないか確かめて、来ていたら表示する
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

  // 3. 吹き出しを押したときと、「コピー」を押したとき
  //    メッセージは自動更新で入れ替わるので、1つ1つではなく外側の box でまとめて受け取る（イベント委譲）
  box.addEventListener("click", async function (e) {
    const copyButton = e.target.closest("[data-copy]");
    if (copyButton) {
      const body = copyButton.closest(".message").querySelector(".message__body");
      await copyText(body.textContent);
      closeMenus();
      showToast("コピーしました");
      return;
    }

    const bubble = e.target.closest(".message__body");
    if (bubble) {
      const message = bubble.closest(".message");
      const wasOpen = message.classList.contains("is-open");
      closeMenus();                                   // ほかの吹き出しのボタンは閉じる
      if (!wasOpen) message.classList.add("is-open"); // 押した吹き出しのボタンを開く（もう一度押すと閉じる）
    }
  });

  // 「送信取消」など data-confirm が付いたフォームは、送る前に確認する。「キャンセル」なら送らない
  document.addEventListener("submit", function (e) {
    const message = e.target.dataset.confirm;
    if (message && !confirm(message)) {
      e.preventDefault();
    }
  });

  function closeMenus() {
    box.querySelectorAll(".message.is-open").forEach(function (m) {
      m.classList.remove("is-open");
    });
  }

  // 本文をクリップボードにコピーする
  async function copyText(text) {
    try {
      await navigator.clipboard.writeText(text);
    } catch (err) {
      // navigator.clipboard が使えない環境（http で別のパソコンから開いた場合など）では、昔ながらの方法でコピーする
      const temp = document.createElement("textarea");
      temp.value = text;
      document.body.appendChild(temp);
      temp.select();
      document.execCommand("copy");
      temp.remove();
    }
  }

  // 画面下に「コピーしました」を少しの間だけ出す
  function showToast(text) {
    const toast = document.createElement("div");
    toast.className = "toast";
    toast.textContent = text;
    document.body.appendChild(toast);
    setTimeout(function () { toast.remove(); }, 1500);
  }

  // 4. 新しいメッセージの確認（ポーリング）
  //    同じ画面をこっそり読み込み直し、メッセージ部分（id="messages"）だけを入れ替える。
  //    入力欄はそのままなので、打っている途中の文字は消えない。
  //    比べる相手は「前回サーバーから受け取ったHTML」。今の画面と比べると、
  //    吹き出しのボタンを開いただけで「変わった」と判定されて、3秒ごとに閉じてしまうため
  let lastHtml = box.innerHTML;
  setInterval(async function () {
    try {
      const res = await fetch(location.href);
      if (!res.ok || res.redirected) return; // ログアウトされた場合などは何もしない
      const doc = new DOMParser().parseFromString(await res.text(), "text/html");
      // 左の一覧（ほかの人から来た、まだ読んでいない数）も新しくする
      const list = document.getElementById("talk-users");
      const latestList = doc.getElementById("talk-users");
      if (list && latestList && list.innerHTML !== latestList.innerHTML) {
        list.innerHTML = latestList.innerHTML;
      }

      // 下のメニューの「トーク」の合計も新しくする
      const tabbar = document.getElementById("tabbar");
      const latestTabbar = doc.getElementById("tabbar");
      if (tabbar && latestTabbar && tabbar.innerHTML !== latestTabbar.innerHTML) {
        tabbar.innerHTML = latestTabbar.innerHTML;
      }

      const latest = doc.getElementById("messages");
      if (!latest || latest.innerHTML === lastHtml) return; // 変化なし
      lastHtml = latest.innerHTML;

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
