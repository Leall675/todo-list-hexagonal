package com.leall.todo_list.adapters.in.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.leall.todo_list.adapters.in.converter.TodoConverter;
import com.leall.todo_list.adapters.in.dto.TodoRequest;
import com.leall.todo_list.adapters.in.dto.TodoResponse;
import com.leall.todo_list.application.core.domain.Todo;
import com.leall.todo_list.application.ports.in.TodoInputPort;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoConverter todoConverter;
    private final TodoInputPort todoInputPort;

    @PostMapping
    public ResponseEntity<Void> createTodo(@Valid @RequestBody TodoRequest todoRequest){
        Todo todo = todoConverter.toDomain(todoRequest);
        todoInputPort.createTodo(todo);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<TodoResponse> getTodoById(@PathVariable Long id ) {
        Todo todo = todoInputPort.getTodoById(id);
        TodoResponse todoResponse = todoConverter.toResponse(todo);
        return ResponseEntity.ok(todoResponse);
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> getAllTodos() {
        List<Todo> todos = todoInputPort.getAllTodos();
        List<TodoResponse> todoResponses = todos.stream().map(todoConverter::toResponse).toList();
        return ResponseEntity.ok(todoResponses);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> completeTodo(@PathVariable Long id) {
        todoInputPort.completeTodo(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTodo(@PathVariable Long id) {
        todoInputPort.deleteTodo(id);
        return ResponseEntity.noContent().build();
    }

}
