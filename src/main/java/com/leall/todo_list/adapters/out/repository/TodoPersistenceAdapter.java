package com.leall.todo_list.adapters.out.repository;

import org.springframework.stereotype.Component;

import com.leall.todo_list.adapters.out.entity.TodoEntity;
import com.leall.todo_list.application.core.domain.Todo;
import com.leall.todo_list.application.ports.out.TodoPersistenceOutputPort;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class TodoPersistenceAdapter implements TodoPersistenceOutputPort {

    private final TodoRepository todoRepository;
    
    @Override
    public void save(Todo todo) {
        TodoEntity todoEntity = toEntity(todo);
        todoRepository.save(todoEntity);
    }

    private TodoEntity toEntity(Todo todo) {
        return TodoEntity.builder()
            .description(todo.getDescription())
            .completed(todo.isCompleted())
            .createdAt(todo.getCreatedAt())
            .build();
    }
    
}
