package com.leall.todo_list.application.core.exception;

public class TodoAlreadyCompletedException extends RuntimeException{
    public TodoAlreadyCompletedException(String message) {
        super(message);
    }
}
