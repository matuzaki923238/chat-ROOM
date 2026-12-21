// ホームの歯車（⚙）メニュー
// 開け閉めそのものは HTML の <details> がしてくれる。ここでは「閉じ方」を足すだけ
//   ・メニューの外を押したら閉じる
//   ・Esc キーを押したら閉じる
(function () {
  const menu = document.querySelector('.settings');
  if (!menu) {
    return;
  }

  // 画面のどこかが押されたとき、押した場所がメニューの外なら閉じる
  document.addEventListener('click', function (event) {
    if (menu.open && !menu.contains(event.target)) {
      menu.open = false;
    }
  });

  // Esc キーで閉じる
  document.addEventListener('keydown', function (event) {
    if (event.key === 'Escape' && menu.open) {
      menu.open = false;
    }
  });
})();
