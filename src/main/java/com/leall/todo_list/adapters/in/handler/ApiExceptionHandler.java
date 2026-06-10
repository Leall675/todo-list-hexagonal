package com.leall.todo_list.adapters.in.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.leall.todo_list.adapters.in.dto.ExceptionResponse;
import com.leall.todo_list.application.core.exception.TodoNotFoundException;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(TodoNotFoundException.class)
    public ResponseEntity<ExceptionResponse> handleTodoNotFoundException(TodoNotFoundException ex) {
        ExceptionResponse exceptionResponse = buildExceptionResponse(HttpStatus.NOT_FOUND, ex.getMessage(), "Não existe uma tarefa para o id informado");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exceptionResponse);
    }

    private ExceptionResponse buildExceptionResponse(HttpStatus status, String message, String description) {
        return ExceptionResponse.builder()
            .status(status.value())
            .message(message)
            .description(description)
            .build();
    }
    
}
