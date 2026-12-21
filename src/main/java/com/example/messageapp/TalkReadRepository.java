package com.example.messageapp;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// 「どこまで読んだか」の記録を検索・保存する窓口
public interface TalkReadRepository extends JpaRepository<TalkRead, Long> {

    // 自分が、この相手とのトークを最後に開いた記録（一度も開いていなければ空）
    Optional<TalkRead> findByUserIdAndPartnerId(Long userId, Long partnerId);
}
