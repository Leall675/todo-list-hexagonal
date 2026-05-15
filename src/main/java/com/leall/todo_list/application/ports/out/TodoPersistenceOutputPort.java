package com.leall.todo_list.application.ports.out;

import com.leall.todo_list.application.core.domain.Todo;

public interface TodoPersistenceOutputPort {
    
    void save(Todo todo);
    
}
