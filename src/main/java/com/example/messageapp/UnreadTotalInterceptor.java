package com.example.messageapp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// 下のメニューに出す数字を、すべての画面に渡す係
//   unreadTotal  … 「トーク」：まだ読んでいないメッセージの合計
//   unseenNotices … 「通知」：通知画面を最後に開いたあとに来た通知の数
//
// postHandle … 画面ごとの処理（コントローラ）が終わったあと、画面（HTML）を作る直前に動く
// トーク画面を開くと、コントローラの中で「ここまで読んだ」と記録される。
// その記録のあとで数えないと、今開いたトークの分まで合計に入ってしまうため、ここで数える
// （通知画面を開いたときの「ここまで見た」も同じ）
@Component
public class UnreadTotalInterceptor implements HandlerInterceptor {

    private final UnreadCounter unreadCounter;
    private final Notifications notifications;
    private final UserRepository users;

    public UnreadTotalInterceptor(UnreadCounter unreadCounter, Notifications notifications,
                                  UserRepository users) {
        this.unreadCounter = unreadCounter;
        this.notifications = notifications;
        this.users = users;
    }

    @Override
    public void postHandle(HttpServletRequest req, HttpServletResponse res, Object handler,
                           ModelAndView mav) {
        // 画面を作らないとき（別の画面へ移すだけのとき など）は数えない
        if (mav == null || mav.getViewName() == null || mav.getViewName().startsWith("redirect:")) {
            return;
        }
        HttpSession session = req.getSession(false);
        Object userId = session == null ? null : session.getAttribute("userId");
        if (userId != null) {
            mav.addObject("unreadTotal", unreadCounter.totalFor((Long) userId));
            users.findById((Long) userId).ifPresent(me ->
                    mav.addObject("unseenNotices", notifications.unseenCount(me)));
        }
    }
}
