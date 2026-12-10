package com.example.messageapp;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

// トーク削除の記録を検索・保存する窓口
public interface TalkDeletionRepository extends JpaRepository<TalkDeletion, Long> {

    // 自分が、この相手とのトークを削除した記録（無ければ空）
    Optional<TalkDeletion> findByUserIdAndPartnerId(Long userId, Long partnerId);
}
