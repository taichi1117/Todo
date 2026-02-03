package com.example.todoapp.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import com.example.todoapp.domain.Todo;


public class InMemoryTodoRepository implements TodoRepository {

    private final AtomicLong seq = new AtomicLong(0);
    private final List<Todo> store = new ArrayList<>();

    @Override
    public Todo save(String title) {
        Todo todo = new Todo(seq.incrementAndGet(), title);
        store.add(todo);
        return todo;
    }

    @Override
    public List<Todo> findAll() {
        return List.copyOf(store);
    }
}
