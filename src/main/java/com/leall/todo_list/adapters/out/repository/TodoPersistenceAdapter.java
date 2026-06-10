package com.leall.todo_list.adapters.out.repository;

import java.util.List;
import java.util.Optional;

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

    @Override
    public Optional<Todo> getTodoById(Long id) {
        Optional<TodoEntity> todoEntity = todoRepository.findById(id);
        return todoEntity.map(this::toDomain);
    }

    @Override
    public List<Todo> getAllTodos() {
        List<TodoEntity> todoEntities = todoRepository.findAll();
        return todoEntities.stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteTodo(Long id) {
        todoRepository.deleteById(id);
    }

    private TodoEntity toEntity(Todo todo) {
        return TodoEntity.builder()
            .id(todo.getId())
            .description(todo.getDescription())
            .completed(todo.isCompleted())
            .createdAt(todo.getCreatedAt())
            .build();
    }

    private Todo toDomain(TodoEntity todoEntity) {
        return Todo.builder()
            .id(todoEntity.getId())
            .description(todoEntity.getDescription())
            .completed(todoEntity.isCompleted())
            .createdAt(todoEntity.getCreatedAt())
            .build();
    }
    
}
