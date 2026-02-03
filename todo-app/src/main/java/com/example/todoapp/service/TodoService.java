package com.example.todoapp.service;

import java.util.List;

import com.example.todoapp.domain.Todo;

public interface TodoService {
    Todo create(String title);
    List<Todo> list();
}
