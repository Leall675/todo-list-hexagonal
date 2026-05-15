package com.leall.todo_list.application.core.domain;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Todo {

    private Long id;
    private String description;
    private boolean completed;
    private LocalDateTime createdAt;
    
}
