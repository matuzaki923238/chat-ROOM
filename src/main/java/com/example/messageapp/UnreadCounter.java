package com.example.messageapp;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

// 「その人から、まだ読んでいないメッセージが何件あるか」を数える係
// ホーム画面とトーク画面の両方で使うので、1か所にまとめている
@Component
public class UnreadCounter {

    private final MessageRepository messages;
    private final TalkReadRepository reads;
    private final TalkDeletionRepository deletions;

    public UnreadCounter(MessageRepository messages, TalkReadRepository reads,
                         TalkDeletionRepository deletions) {
        this.messages = messages;
        this.reads = reads;
        this.deletions = deletions;
    }

    // 相手ごとの、まだ読んでいない数。1件以上ある相手だけを入れる
    //   キー = 相手の番号、値 = 件数（例：{5=3} … 番号5の人から3件）
    public Map<Long, Long> countFor(Long userId, List<User> partners) {
        Map<Long, Long> result = new HashMap<>();
        for (User p : partners) {
            long n = count(userId, p.getId());
            if (n > 0) {
                result.put(p.getId(), n);
            }
        }
        return result;
    }

    // 全員分の合計（下のメニューの「トーク」に出す数）
    // まだ読んでいないメッセージがあり得るのは、自分にメッセージを送ってきた人だけなので、その人たちを数える
    public long totalFor(Long userId) {
        long total = 0;
        for (User sender : messages.findSendersTo(userId)) {
            total += count(userId, sender.getId());
        }
        return total;
    }

    // 1人分を数える（通知画面でも使うので public にしている）
    // 数えるのは「相手から自分に来た」「送信取消されていない」「読んだ日時より後の」メッセージ
    // トークを削除していたら、削除した日時より前のものは数えない（画面に出ないため）
    public long count(Long userId, Long partnerId) {
        LocalDateTime since = null;
        Optional<TalkRead> read = reads.findByUserIdAndPartnerId(userId, partnerId);
        if (read.isPresent()) {
            since = read.get().getReadAt();
        }
        Optional<TalkDeletion> deletion = deletions.findByUserIdAndPartnerId(userId, partnerId);
        if (deletion.isPresent() && (since == null || deletion.get().getDeletedAt().isAfter(since))) {
            since = deletion.get().getDeletedAt();
        }
        if (since == null) {
            // 一度も開いていない相手は、来たメッセージ全部がまだ読んでいないもの
            return messages.countReceived(partnerId, userId);
        }
        return messages.countReceivedAfter(partnerId, userId, since);
    }
}
