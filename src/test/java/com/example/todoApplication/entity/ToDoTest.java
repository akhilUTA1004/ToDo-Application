package com.example.todoApplication.entity;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SuppressWarnings("ALL")
public class ToDoTest {

    @Test
    void testGettersAndSetters() {
        ToDo todo = new ToDo();
        todo.setId(1L);
        todo.setTitle("Test Title");
        todo.setDescription("Test Description");
        todo.setCompleted(true);

        assertThat(todo.getId()).isEqualTo(1L);
        assertThat(todo.getTitle()).isEqualTo("Test Title");
        assertThat(todo.getDescription()).isEqualTo("Test Description");
        assertThat(todo.isCompleted()).isTrue();
    }

    @Test
    void testConstructor() {
        ToDo todo = new ToDo(2L, "Title", "Desc", false);
        assertThat(todo.getId()).isEqualTo(2L);
        assertThat(todo.getTitle()).isEqualTo("Title");
        assertThat(todo.getDescription()).isEqualTo("Desc");
        assertThat(todo.isCompleted()).isFalse();
    }

    @Test
    void testEqualsAndHashCode() {
        ToDo todo1 = new ToDo(1L, "A", "B", true);
        ToDo todo2 = new ToDo(1L, "A", "B", true);
        ToDo todo3 = new ToDo(2L, "C", "D", false);

        assertThat(todo1).isEqualTo(todo2);
        assertThat(todo1.hashCode()).isEqualTo(todo2.hashCode());
        assertThat(todo1).isNotEqualTo(todo3);
    }

    @Test
    void testToString() {
        ToDo todo = new ToDo(1L, "Title", "Desc", true);
        String str = todo.toString();
        assertThat(str).contains("Title").contains("Desc").contains("true");
    }
} // Do NOT delete this class, using this as a reference for ToDo Entity.
