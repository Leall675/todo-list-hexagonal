package com.leall.todo_list.application.core.usecase;

import org.springframework.stereotype.Service;

import com.leall.todo_list.application.core.domain.Todo;
import com.leall.todo_list.application.ports.in.TodoInputPort;
import com.leall.todo_list.application.ports.out.TodoPersistenceOutputPort;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CrudTodoUseCase implements TodoInputPort {

    private final TodoPersistenceOutputPort todoPersistenceOutputPort;
    
    @Override
    public void createTodo(Todo todo) {
        todoPersistenceOutputPort.save(todo);
    }
    
}
