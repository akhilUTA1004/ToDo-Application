package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.example.entity.ToDo;

public interface ToDoRepository extends JpaRepository<ToDo, Long> {
}
