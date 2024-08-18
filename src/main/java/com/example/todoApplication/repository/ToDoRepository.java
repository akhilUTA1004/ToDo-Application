package com.example.todoApplication.repository;

import com.example.todoApplication.entity.ToDo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ToDoRepository extends JpaRepository<ToDo, Long> {

    List<ToDo> findByCompleted(boolean completed);

    ToDo findByTitleAndDescriptionAndCompleted(String title, String description, boolean completed);

    ToDo findFirstByOrderByIdDesc();

    @Query("SELECT COALESCE(MAX(t.id), 0) FROM ToDo t")
    Long findRecentIdByQuery();

    @Query("SELECT t FROM ToDo t WHERE t.id = (SELECT MAX(t2.id) FROM ToDo t2)")
    ToDo findRecentToDoByQuery();
//    List<ToDo> findByCompleted(boolean completed, Pageable pageable);
//    List<ToDo> findByCompleted(boolean completed, Pageable pageable, String sortField);
//    List<ToDo> findByCompleted(boolean completed, String name);
//    List<ToDo> findByCompleted(boolean completed, String name, Pageable pageable);
//    List<ToDo> findByCompleted(boolean completed, String name, Pageable pageable, String sort);
//    List<ToDo> findByName(String name);
//    List<ToDo> findByName(String name, Pageable pageable);
//    List<ToDo> findByName(String name, Pageable pageable, String sort);
//    List<ToDo> findByName(String name, String sort);
//    List<ToDo> findByTitle(String title);
//    List<ToDo> findByTitle(String title, Pageable pageable);
//    List<ToDo> findByTitle(String title, Pageable pageable, String sort);
//    List<ToDo> findByTitle(String title, String sort);
//    List<ToDo> findByTitle(String title, String sort, String name);
//    List<ToDo> findByDescription(String description);
//    List<ToDo> findByDescription(String description, Pageable pageable);
//    List<ToDo> findByDescription(String description, String sort);
//    List<ToDo> findByDescription(String description, String sort, String name);
//    List<ToDo> findByIdTitleAndCompleted(long id, boolean completed);
//    List<ToDo> findByIdTitleAndCompleted(long id, boolean completed, String name);
//    List<ToDo> findByIdTitleAndCompleted(long id, boolean completed, String name, String sort);
//    List<ToDo> findByIdTitleAndCompleted(long id, boolean completed, String name, Pageable pageable);
//    List<ToDo> findByIdTitleAndCompleted(long id, boolean completed, String name, Pageable pageable, String sort);
//    List<ToDo> findByDescriptionAndCompleted(boolean completed, String description);
//    List<ToDo> findByDescriptionAndCompleted(boolean completed, String description, String sort);
//    List<ToDo> findByDescriptionAndCompleted(boolean completed, String description, String sort, String name);
//    List<ToDo> findByTitleAndDescription(String title, String description);
//    List<ToDo> findByTitleAndDescription(String title, String description, String sort);
//    List<ToDo> findByTitleAndDescription(String title, String description, String sort, String name);
//    List<ToDo> findByDescriptionAndTitle(String description, String title);
//    List<ToDo> findByDescriptionAndTitle(String description, String title, String sort);
//    List<ToDo> findByDescriptionAndTitle(String description, String title, String sort, String name);
//    List<ToDo> findByDescriptionAndTitleAndCompleted(String description, String title, boolean completed);
//    List<ToDo> findByDescriptionAndTitleAndCompleted(String description, String title, boolean completed, String name);
//    List<ToDo> findByDescriptionAndTitleAndCompleted(String description, String title, String name, String sort);
//    List<ToDo> findByDescriptionAndId(String description, long id);
//    List<ToDo> findByDescriptionAndId(String description, long id, String sort);


}
