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

    // test server connectivity
    @GetMapping("/test")
    private String testEndpoint() {
        return "Test Endpoint is working!";
    }

    // get all items
    @GetMapping("/getAll")
    private Response getAllToDos() {
        return Response.builder()
                .size(toDoService.getSize())
                .todos(toDoService.getAllToDos())
                .build();

    }

    // get item by id
    @GetMapping("/get")
    private Response getToDoById(@RequestParam Long id) {
        return Response.builder()
                .size(toDoService.getSize())
                .toDo(toDoService.getToDoById(id))
                .build();
    }

    // complete item
    @GetMapping("/getCompleted")
    private Response getCompleted(@RequestParam boolean isCompleted) {
        if(isCompleted)
            return Response.builder()
                .size(toDoService.getSize())
                .todos(toDoService.findCompleted())
                .build();
        return Response.builder()
                .size(toDoService.getSize())
                .todos(toDoService.findNotCompleted())
                .build();
    }

    // add a item to list
    @PostMapping("/create")
    private Response createToDo(@RequestBody ToDo toDo) {
        ToDo createdToDo = toDoService.createToDo(toDo); // call a service to create the todo record.

        //testing JPA limits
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

    // add multiple items to list
    @PostMapping("/createMultipleToDos")
    private List<ToDo> createdMultipleToDos(@RequestBody List<ToDo> toDoList) {
        List<ToDo> updatedToDos = new ArrayList<>();
        for (ToDo toDo : toDoList)
            updatedToDos.add(toDoService.createToDo(toDo));
        return updatedToDos;
    }

    // update item
    @PutMapping("/update")
    private ToDo updateToDo(@RequestParam Long id, @RequestBody ToDo toDo) {
        return toDoService.updateToDo(id, toDo);
    }

    // delete item by id
    @DeleteMapping("/delete")
    private ResponseEntity<String> deleteToDoById(@RequestParam Long id) {
        if (toDoService.existsById(id)) {
            toDoService.deleteToDoById(id);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("ToDo with ID " + id + " deleted."); // 202 Request Accepted
        } else {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build(); // 204 Not Found
        }
    }

    // Delete all items
    @DeleteMapping("/clearAll")
    private ResponseEntity<String> clearAllToDos() {
        Long id = toDoService.getSize();
        if (!toDoService.getAllToDos().isEmpty()) {
            toDoService.deleteAllToDos();
            return ResponseEntity.status(HttpStatus.ACCEPTED).body("All " + id + " ToDo items are deleted."); // 202 Request Accepted
        } else return ResponseEntity.status(HttpStatus.NO_CONTENT).body("No ToDos found."); // 404 Not Found
    }

    // get items count
    @GetMapping("/count")
    private Response countToDos() {
        return Response.builder()
                .size(toDoService.getSize())
                .build();
    }

    // Complete one item
    @GetMapping("/complete")
    private Response completeToDoById(@RequestParam Long id) {
        return Response.builder()
                .size(1L)
                .toDo(toDoService.completeToDo(id))
                .build();
    }
}

