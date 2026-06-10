package com.leall.todo_list.adapters.out.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.leall.todo_list.adapters.out.entity.TodoEntity;

@Repository
public interface TodoRepository extends JpaRepository<TodoEntity, Long> {

    Optional<TodoEntity> findByDescriptionIgnoreCase(String description);
}