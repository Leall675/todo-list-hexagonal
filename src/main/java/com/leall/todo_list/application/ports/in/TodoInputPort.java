package com.leall.todo_list.application.ports.in;

import java.util.List;

import com.leall.todo_list.application.core.domain.Todo;

public interface TodoInputPort {
    
    void createTodo(Todo todo);

    Todo getTodoById(Long id);

    List<Todo> getAllTodos();

    void completeTodo(Long id);

    void deleteTodo(Long id);
    
}
