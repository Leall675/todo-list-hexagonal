package com.leall.todo_list.adapters.in.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.leall.todo_list.adapters.in.converter.TodoConverter;
import com.leall.todo_list.adapters.in.dto.TodoRequest;
import com.leall.todo_list.application.core.domain.Todo;
import com.leall.todo_list.application.ports.in.TodoInputPort;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoConverter todoConverter;
    private final TodoInputPort todoInputPort;

    @PostMapping
    public ResponseEntity<Void> createTodo(@RequestBody TodoRequest todoRequest){
        Todo todo = todoConverter.toDomain(todoRequest);
        todoInputPort.createTodo(todo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
    
}
