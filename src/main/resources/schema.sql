-- テーブルの形（SQLite）。アプリの起動時に毎回実行される
-- if not exists … すでにテーブルがあるときは何もしない（データは消えない）
--
-- JPA（Hibernate）の自動作成にまかせると、SQLiteでは次の2つの決まりが付かないので、ここで自分で書いている
--   references … 「いる利用者の番号」しか入れられない（外部キー）
--   unique(a, b) … 同じ組み合わせを2行入れられない（例：同じ友だちを2回追加できない）

-- 利用者（User.java）
create table if not exists users (
    id                    integer primary key autoincrement,
    name                  varchar(255),
    email                 varchar(255) unique,
    password_digest       varchar(255),
    notifications_seen_at timestamp
);

-- メッセージ（Message.java）
create table if not exists messages (
    id          integer primary key autoincrement,
    sender_id   bigint        not null references users(id),
    receiver_id bigint        not null references users(id),
    body        varchar(1000) not null,
    created_at  timestamp     not null,
    unsent_at   timestamp
);

-- 友だち関係（Friendship.java）
create table if not exists friendships (
    id         integer primary key autoincrement,
    user_id    bigint not null references users(id),
    friend_id  bigint not null references users(id),
    created_at timestamp,
    unique (user_id, friend_id)
);

-- どこまで読んだか（TalkRead.java）
create table if not exists talk_reads (
    id         integer primary key autoincrement,
    user_id    bigint    not null references users(id),
    partner_id bigint    not null references users(id),
    read_at    timestamp not null,
    unique (user_id, partner_id)
);

-- トーク削除の記録（TalkDeletion.java）
create table if not exists talk_deletions (
    id         integer primary key autoincrement,
    user_id    bigint    not null references users(id),
    partner_id bigint    not null references users(id),
    deleted_at timestamp not null,
    unique (user_id, partner_id)
);
