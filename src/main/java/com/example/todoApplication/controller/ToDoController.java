package com.example.todoApplication.controller;

import com.example.todoApplication.dto.Response;
import com.example.todoApplication.entity.ToDo;
import com.example.todoApplication.service.ToDoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@RestController
@RequestMapping("/todos")
public class ToDoController {

    private final ToDoService toDoService;

    public ToDoController(ToDoService toDoService) {
        this.toDoService = toDoService;
    }

    @GetMapping("/test")
    private String testEndpoint() {
        return "Test Endpoint is working!";
    }

    @GetMapping("/getAll")
    private Response getAllToDos() {
        return Response.builder()
                .size(toDoService.getSize())
                .todos(toDoService.getAllToDos())
                .build();

    }

    @GetMapping("/get")
    private Response getToDoById(@RequestParam Long id) {
        return Response.builder()
                .size(toDoService.getSize())
                .toDo(toDoService.getToDoById(id))
                .build();
    }

    @PostMapping("/create")
    private Response createToDo(@RequestBody ToDo toDo) {
        ToDo createdToDo = toDoService.createToDo(toDo); // call a service to create the todo record.

        Long id = switch ((new Random()).nextInt(1, 6)) {
            case 1 -> toDoService.findRecentIdByQuery();
            case 2 -> toDoService.findRecentToDoByQuery().getId();
            case 3 -> toDoService.findByTitleAndDescriptionAndCompleted(createdToDo).getId();
            case 4 -> toDoService.findRecentId();
            case 5 -> toDoService.findRecentId2();
            default -> throw new IllegalStateException("Error at random choice");
        };

        if (id == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Error in processing the request");
        }

        return Response.builder()
                .size(toDoService.getSize())
                .toDo(toDoService.getToDoById(id))
                .build();
    }

    @PostMapping("/createMultipleToDos")
    private List<ToDo> createdMultipleToDos(@RequestBody List<ToDo> toDoList) {
        List<ToDo> updatedToDos = new ArrayList<>();
        for (ToDo toDo : toDoList)
            updatedToDos.add(toDoService.createToDo(toDo));
        return updatedToDos;
    }

    @PutMapping("/update")
    private ToDo updateToDo(@RequestParam Long id, @RequestBody ToDo toDo) {
        return toDoService.updateToDo(id, toDo);
    }

    @DeleteMapping("/delete")
    private ResponseEntity<String> deleteToDoById(@RequestParam Long id) {
        if (toDoService.existsById(id)) {
            toDoService.deleteToDoById(id);
            return ResponseEntity.noContent().build(); // 204 No Content
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ToDo with ID " + id + " not found."); // 404 Not Found
        }
    }

    @DeleteMapping("/clearAll")
    private ResponseEntity<String> clearAllToDos() {
        if (!toDoService.getAllToDos().isEmpty()) {
            toDoService.deleteAllToDos();
            return ResponseEntity.noContent().build(); // 204 No Content
        } else return ResponseEntity.status(HttpStatus.NOT_FOUND).body("No ToDos found."); // 404 Not Found
    }

    @GetMapping("/count")
    private Response countToDos() {
        return Response.builder()
                .size(toDoService.getSize())
                .build();
    }

    @GetMapping("/getAllIds")
    private Response getAllIds() {
        return Response.builder()
                .size(toDoService.getSize())
                .ids(toDoService.findByAllId())
                .build();
    }

    //TODO: sort all completed/not completed, mark as completed/not completed through API Call
}

