package com.leall.todo_list.adapters.in.dto;

import jakarta.validation.constraints.NotBlank;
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
public class TodoRequest {

    @NotBlank(message = "O campo 'description' para a descrição da tarefa é obrigatório")
    private String description;
    
}
