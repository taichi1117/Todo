package com.example.todoapp.repository;

import java.util.List;

import com.example.todoapp.domain.Todo;

public interface TodoRepository {
    Todo save(String title);
    List<Todo> findAll();
}
