package com.cevatraining.jsf.todo.mapper;

import java.util.List;
import java.util.stream.Collectors;

import com.cevatraining.jsf.todo.dto.TodoDTO;
import com.cevatraining.jsf.todo.model.Todo;

public class TodoMapper {

    // DTO → ENTITY
    public static Todo toEntity(TodoDTO dto) {
        if (dto == null) return null;

        Todo todo = new Todo();
        todo.setId(dto.getId());
        todo.setTitle(dto.getTitle());
        todo.setDescription(dto.getDescription());
        todo.setPriority(dto.getPriority());
        todo.setDueDate(dto.getDueDate());
        todo.setEdit(dto.isEdit());
        return todo;
    }

    // ENTITY → DTO
    public static TodoDTO toDTO(Todo entity) {
        if (entity == null) return null;

        TodoDTO dto = new TodoDTO();
        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setPriority(entity.getPriority());
        dto.setDueDate(entity.getDueDate());
        dto.setEdit(entity.isEdit());
        return dto;
    }

    // ENTITY LIST → DTO LIST
    public static List<TodoDTO> toDTOList(List<Todo> todos) {
        return todos.stream()
                .map(TodoMapper::toDTO)
                .collect(Collectors.toList());
    }
}
