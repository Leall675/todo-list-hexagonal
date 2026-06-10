package com.leall.todo_list.application.ports.out;


import java.util.List;
import java.util.Optional;

import com.leall.todo_list.application.core.domain.Todo;

public interface TodoPersistenceOutputPort {
    
    void save(Todo todo);

    Optional<Todo> getTodoById(Long id);

    List<Todo> getAllTodos();

    void deleteTodo(Long id);
    
}
