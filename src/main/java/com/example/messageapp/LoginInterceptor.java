package com.example.messageapp;

import java.io.IOException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// 部品4：守り（Railsの before_action :require_login）
// すべての画面を表示する前に、ここが先に動く
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler)
            throws IOException {
        // セッションに利用者の番号がなければ、未ログインなのでログイン画面へ移す
        if (req.getSession().getAttribute("userId") == null) {
            // 開こうとした画面を覚えておき、ログインのあとにそこへ進ませる
            // （ログイン画面の「パスワードを変更」→ ログイン → パスワード変更画面、のため）
            // 覚えるのはこのサイトの中の道（/profile/password など）だけ。外のサイトへ飛ばされる心配がない
            // 画面（HTML）を開こうとしたときだけ覚える。ブラウザが裏で取りに来るアイコン（/favicon.ico）などは覚えない
            String accept = req.getHeader("Accept");
            if ("GET".equals(req.getMethod()) && accept != null && accept.contains("text/html")) {
                req.getSession().setAttribute("afterLogin", req.getRequestURI());
            }
            res.sendRedirect("/login");
            return false; // false を返すと、本来の画面の処理には進まない
        }
        return true; // ログイン済みなら、そのまま本来の画面へ進む
    }
}
