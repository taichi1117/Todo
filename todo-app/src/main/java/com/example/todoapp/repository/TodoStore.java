package com.example.todoapp.repository;

import java.util.ArrayList;
import java.util.List;

import com.example.todoapp.domain.Todo;

public class TodoStore {
    public long nextId = 1L;
    public List<Todo> todos = new ArrayList<>();

    public TodoStore() {}
}
