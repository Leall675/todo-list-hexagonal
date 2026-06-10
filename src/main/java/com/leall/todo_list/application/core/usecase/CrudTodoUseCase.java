package com.leall.todo_list.application.core.usecase;

import java.util.List;

import org.springframework.stereotype.Service;

import com.leall.todo_list.application.core.domain.Todo;
import com.leall.todo_list.application.core.exception.TodoAlreadyCompletedException;
import com.leall.todo_list.application.core.exception.TodoNotFoundException;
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

    @Override
    public Todo getTodoById(Long id) {
        return todoPersistenceOutputPort.getTodoById(id).orElseThrow(() -> new TodoNotFoundException(String.format("Tarefa do id %d não encontrada", id)));
    }

    @Override
    public List<Todo> getAllTodos() {
        return todoPersistenceOutputPort.getAllTodos();
    }

    @Override
    public void completeTodo(Long id) {
        Todo todo = this.getTodoById(id);
        if (todo.isCompleted()){
            throw new TodoAlreadyCompletedException(String.format("Tarefa do id %d já concluída", id));
        }
        todo.setCompleted(true);
        todoPersistenceOutputPort.save(todo);
    }

    @Override
    public void deleteTodo(Long id) {
        Todo todo = this.getTodoById(id);
        todoPersistenceOutputPort.deleteTodo(todo.getId());
    }
    
}
