// 画面の自動更新（相手を選んだトーク画面以外で使う。相手を選んだトーク画面は talk.js が行う）
//   3秒ごとに同じ画面をこっそり読み込み直し、変わったところだけを入れ替える
//   入れ替えるのは data-refresh が付いた部分だけ
//     ・下のメニュー（「トーク」「通知」の数字）
//     ・ホームの友だち一覧、トーク一覧、通知の一覧
//   入力欄や歯車メニューには付けていないので、打っている文字や開いたメニューはそのまま
(function () {
  // 読み込む先。ふつうは今の画面と同じURL。<body> に data-refresh-url があれば、そちらを使う
  const url = document.body.dataset.refreshUrl || location.href;
  let loading = false; // 読み込み中に、次の読み込みを重ねないための目印

  // 比べる相手は「前回サーバーから受け取ったHTML」（talk.js と同じ考え方）
  const last = {};
  document.querySelectorAll("[data-refresh]").forEach(function (part) {
    last[part.id] = part.innerHTML;
  });

  async function refresh() {
    // 別のタブを見ている間は止める
    // （通知画面を読み込むと「見た」と記録されるので、見ていないのに数字が消えるのを防ぐ）
    if (document.hidden || loading) return;
    loading = true;
    try {
      const res = await fetch(url);
      if (!res.ok || res.redirected) return; // ログアウトされた場合などは何もしない
      const doc = new DOMParser().parseFromString(await res.text(), "text/html");
      document.querySelectorAll("[data-refresh]").forEach(function (part) {
        const latest = doc.getElementById(part.id);
        if (!latest || latest.innerHTML === last[part.id]) return; // 変化なし
        last[part.id] = latest.innerHTML;
        part.innerHTML = latest.innerHTML;
      });
    } catch (err) {
      // 通信が一時的に失敗しても、次の3秒後にまた試す
    } finally {
      loading = false;
    }
  }

  setInterval(refresh, 3000);
  // 別のタブから戻ってきたら、3秒待たずにすぐ新しくする
  document.addEventListener("visibilitychange", refresh);
})();
