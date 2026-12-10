package com.example.messageapp;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

// 下のメニューの「トーク」に出す、まだ読んでいないメッセージの合計を、すべての画面に渡す係
//
// postHandle … 画面ごとの処理（コントローラ）が終わったあと、画面（HTML）を作る直前に動く
// トーク画面を開くと、コントローラの中で「ここまで読んだ」と記録される。
// その記録のあとで数えないと、今開いたトークの分まで合計に入ってしまうため、ここで数える
@Component
public class UnreadTotalInterceptor implements HandlerInterceptor {

    private final UnreadCounter unreadCounter;

    public UnreadTotalInterceptor(UnreadCounter unreadCounter) {
        this.unreadCounter = unreadCounter;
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
        }
    }
}
