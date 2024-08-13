package com.example.todoApplication.controller;

import com.example.todoApplication.entity.ToDo;
import com.example.todoApplication.service.ToDoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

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
    private List<ToDo> getAllToDos() {
        return toDoService.getAllToDos();
    }

    @GetMapping("/get")
    private ToDo getToDoById(@RequestParam Long id) {
        return toDoService.getToDoById(id);
    }

    @PostMapping("/create")
    private ToDo createToDo(@RequestBody ToDo toDo) {
        return toDoService.createToDo(toDo);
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
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("ToDo with ID " + id + " not found."); // 404 Not Found;
        }
    }

    //TODO: sort all completed/not completed, mark as completed/not completed through API Call, CLear all todos
}

