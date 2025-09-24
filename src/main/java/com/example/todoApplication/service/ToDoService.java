package com.example.todoApplication.service;

import com.example.todoApplication.entity.ToDo;
import com.example.todoApplication.repository.ToDoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ToDoService {

    private final ToDoRepository toDoRepository;

    public ToDoService(ToDoRepository toDoRepository) {
        this.toDoRepository = toDoRepository;
    }

    public List<ToDo> getAllToDos() {
        return toDoRepository.findAll();
    }

    public ToDo getToDoById(Long id) {
        return toDoRepository.findById(id).orElse(null);
    }

    public ToDo createToDo(ToDo toDo) {
        return toDoRepository.save(toDo);
    }

    public ToDo updateToDo(Long id, ToDo toDo) {
        ToDo existingToDo = toDoRepository.findById(id).orElse(null);
        if (existingToDo != null) {
            existingToDo.setTitle(toDo.getTitle());
            existingToDo.setDescription(toDo.getDescription());
            existingToDo.setCompleted(toDo.isCompleted());
            return toDoRepository.save(existingToDo);
        }
        return null;
    }

    public void deleteToDoById(Long id) {
        toDoRepository.deleteById(id);
    }

    public boolean existsById(Long id) {
        return toDoRepository.existsById(id);
    }

    public void deleteAllToDos() {
        toDoRepository.deleteAll();
    }

    public long getSize() {
        return toDoRepository.count();
    }

    public List<ToDo> findCompleted() {
        return toDoRepository.findByCompleted(true);
    }

    public List<ToDo> findNotCompleted() {
        return toDoRepository.findByCompleted(false);
    }

    public ToDo findByTitleAndDescriptionAndCompleted(ToDo toDo) {
        String title = toDo.getTitle();
        String description = toDo.getDescription();
        boolean completed = toDo.isCompleted();
        return toDoRepository.findByTitleAndDescriptionAndCompleted(title, description, completed);
    }

    public List<Long> findByAllId() {
        return toDoRepository.findAll().stream()
                .map(ToDo::getId)
                .toList();
    }

    public Long findRecentId() {
        return toDoRepository.findAll().stream()
                .map(ToDo::getId)
                .max(Long::compareTo)
                .orElse(null);
    }

    public Long findRecentId2() {
        return toDoRepository.findFirstByOrderByIdDesc().getId();
    }

    public Long findRecentIdByQuery() {
        return toDoRepository.findRecentIdByQuery();
    }

    public ToDo findRecentToDoByQuery() {
        return toDoRepository.findRecentToDoByQuery();
    }

    public ToDo completeToDo(Long id){
        ToDo existingToDo = toDoRepository.findById(id).orElse(null);
        assert existingToDo != null;
        if(!existingToDo.isCompleted()) {
            existingToDo.setCompleted(true);
        }
        return toDoRepository.save(existingToDo);
    }
}

