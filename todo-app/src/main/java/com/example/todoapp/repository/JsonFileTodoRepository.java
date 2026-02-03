package com.example.todoapp.repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import jakarta.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.example.todoapp.domain.Todo;

import tools.jackson.databind.ObjectMapper;

@Repository
public class JsonFileTodoRepository implements TodoRepository {

    private final ObjectMapper objectMapper;
    private final Path filePath;

    private final ReentrantLock lock = new ReentrantLock();
    private TodoStore store = new TodoStore();

    public JsonFileTodoRepository(
            ObjectMapper objectMapper,
            @Value("${todo.file-path}") String filePath
    ) {
        this.objectMapper = objectMapper;
        this.filePath = Paths.get(filePath);
    }

    @PostConstruct
    public void init() {
        lock.lock();
        try {
            ensureParentDirectoryExists();
            if (Files.notExists(filePath)) {
                // 初回起動：空データでファイル作成
                persist();
                return;
            }
            // 既存ファイルを読み込み
            byte[] json = Files.readAllBytes(filePath);
            // 空ファイル対策
            if (json.length == 0) {
                this.store = new TodoStore();
                persist();
                return;
            }
            this.store = objectMapper.readValue(json, TodoStore.class);

            // 念のため null 安全（手編集で壊れた場合）
            if (this.store.todos == null) this.store.todos = new java.util.ArrayList<>();
            if (this.store.nextId <= 0) this.store.nextId = guessNextId(this.store.todos);

        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize JSON store: " + filePath, e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Todo save(String title) {
        lock.lock();
        try {
            Todo todo = new Todo(store.nextId++, title);
            store.todos.add(todo);
            try {
				persist();
			} catch (IOException e) {
				// TODO 自動生成された catch ブロック
				e.printStackTrace();
			}
            return todo;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public List<Todo> findAll() {
        lock.lock();
        try {
            // 外部から変更されないようにコピーを返す
            return List.copyOf(store.todos);
        } finally {
            lock.unlock();
        }
    }

    private void ensureParentDirectoryExists() throws IOException {
        Path parent = filePath.getParent();
        if (parent != null && Files.notExists(parent)) {
            Files.createDirectories(parent);
        }
    }

    private void persist() throws IOException {
        // 安全に書く：一時ファイルに書いてから置換（途中で落ちても壊れにくい）
        Path tmp = filePath.resolveSibling(filePath.getFileName().toString() + ".tmp");
        byte[] json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(store);

        Files.write(tmp, json, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        Files.move(tmp, filePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    private long guessNextId(List<Todo> todos) {
        return todos.stream()
                .mapToLong(Todo::id)
                .max()
                .orElse(0L) + 1L;
    }
}
