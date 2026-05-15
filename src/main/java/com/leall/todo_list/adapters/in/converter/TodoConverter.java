package com.leall.todo_list.adapters.in.converter;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

import com.leall.todo_list.adapters.in.dto.TodoRequest;
import com.leall.todo_list.application.core.domain.Todo;

@Component
public class TodoConverter {

    public Todo toDomain(TodoRequest todoRequest) {
        return Todo.builder()
            .description(todoRequest.getDescription())
            .completed(false)
            .createdAt(LocalDateTime.now())
            .build();

    }
    
}
