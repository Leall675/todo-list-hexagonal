package com.leall.todo_list.application.ports.in;

import com.leall.todo_list.application.core.domain.Todo;

public interface TodoInputPort {
    
    void createTodo(Todo todo);
    
}
