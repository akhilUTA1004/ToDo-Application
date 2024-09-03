package com.example.todoApplication.dto;

import com.example.todoApplication.entity.ToDo;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Response {
    private Long size;
    private Long totalSize;
    private Long contentSize;
    private ToDo toDo;
    private List<ToDo> todos;
    private List<Long> ids;
}
