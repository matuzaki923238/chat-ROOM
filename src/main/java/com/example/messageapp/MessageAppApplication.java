package com.example.messageapp;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// アプリの入口。ここから起動すると、同じパッケージ内の部品が自動で読み込まれる
@SpringBootApplication
public class MessageAppApplication {

    public static void main(String[] args) throws IOException {
        // SQLiteのファイルを置くフォルダ（data）を用意する。すでにあれば何もしない
        // SQLiteはファイルは自動で作るが、フォルダは作ってくれないので、初めて起動するPCで必要になる
        Files.createDirectories(Path.of("data"));

        SpringApplication.run(MessageAppApplication.class, args);
    }
}
