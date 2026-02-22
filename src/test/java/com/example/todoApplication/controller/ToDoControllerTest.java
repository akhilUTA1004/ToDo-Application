package com.example.todoApplication.controller;

import com.example.todoApplication.dto.Response;
import com.example.todoApplication.entity.ToDo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class ToDoControllerTest {

    @LocalServerPort
    private int port;

    @Value("classpath:JSONFiles/10ToDoList.json")
    private Resource resource;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    ToDoController toDoController;

    @Test
    void testEndpoint() { // written for code coverage
        String url = "http://localhost:" + port + "/todos/test";
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody())).isEqualTo("Test Endpoint is working!");
    }

    @Test
    void deleteExistingAndNonExistingToDoRecord() throws IOException {
        // Set one record in DB
        String createURL = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<Response> response = restTemplate.postForEntity(createURL, requestBody, Response.class);

        Assertions.assertNotNull(response.getBody());
        Long createdId = Objects.requireNonNull(response.getBody()).getToDo().getId();
        assertSingleRecord(requestBody, response, createdId);

        // Delete existing record in DB
        String deleteURL = "http://localhost:" + port + "/todos/delete?id=" + createdId;
        ResponseEntity<String> deletedResponse = restTemplate.exchange(deleteURL, HttpMethod.DELETE, null, String.class);
        assertThat(deletedResponse.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);
        assertThat(deletedResponse.getBody()).containsPattern("ToDo with ID \\d+ deleted.");

        // Delete non-existing record in DB
        String delete2URL = "http://localhost:" + port + "/todos/delete?id=" + createdId;
        ResponseEntity<String> delete2Response = restTemplate.exchange(delete2URL, HttpMethod.DELETE, null, String.class);
        assertThat(delete2Response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void createToDoRecordAndGetById() throws IOException {
        // Set one record in DB
        String url = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<Response> response = restTemplate.postForEntity(url, requestBody, Response.class);

        Assertions.assertNotNull(response.getBody());
        Long createdId = Objects.requireNonNull(response.getBody()).getToDo().getId();
        assertSingleRecord(requestBody, response, createdId);

        // check using GetByID
        String getByIdURL = "http://localhost:" + port + "/todos/get?id=" + Objects.requireNonNull(response.getBody().getToDo()).getId();
        ResponseEntity<Response> getByIdResponse = restTemplate.getForEntity(getByIdURL, Response.class);
        assertSingleRecord(requestBody, getByIdResponse, createdId);
    }

    @Test
    void createdMultipleAndGetAllToDos() throws IOException {
        // Sending multiple records in DB
        String url = "http://localhost:" + port + "/todos/createMultipleToDos";
        ResponseEntity<List<ToDo>> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(getToDoList()), new ParameterizedTypeReference<List<ToDo>>() {
        });
        assertMultipleToDoListRecords(response);

        // fetching all records from DB
        String getAllURL = "http://localhost:" + port + "/todos/getAll";
        ResponseEntity<Response> getAllResponse = restTemplate.exchange(getAllURL, HttpMethod.GET, null, new ParameterizedTypeReference<Response>() {
        });
        assertMultipleRecords(getAllResponse);
    }

    @Test
    void updateExistingToDoRecord() throws IOException {
        // create a record in DB
        String url = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<Response> response = restTemplate.postForEntity(url, requestBody, Response.class);

        Assertions.assertNotNull(response.getBody());
        Long createdId = Objects.requireNonNull(response.getBody()).getToDo().getId();
        assertSingleRecord(requestBody, response, createdId);

        //update record in DB
        String updateURL = "http://localhost:" + port + "/todos/update?id=" + createdId;
        ToDo updateRequestBody = getToDoList().getLast();
        ResponseEntity<ToDo> updatedResponse = restTemplate.exchange(updateURL, HttpMethod.PUT, new HttpEntity<>(updateRequestBody), ToDo.class);
        assertThat(response.getBody().getToDo().getId()).isEqualTo(Objects.requireNonNull(updatedResponse.getBody()).getId());
        assertSingleToDoRecord(updateRequestBody, updatedResponse, createdId);
    }

    @Test
    void getCompletedAndNotCompletedToDos() throws IOException {
        // Create multiple ToDos with mixed completion status
        String url = "http://localhost:" + port + "/todos/createMultipleToDos";
        restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(getToDoList()), new ParameterizedTypeReference<List<ToDo>>() {
        });

        // Get completed
        String completedURL = "http://localhost:" + port + "/todos/getCompleted?isCompleted=true";
        ResponseEntity<Response> completedResponse = restTemplate.exchange(completedURL, HttpMethod.GET, null, new ParameterizedTypeReference<Response>() {
        });
        assertThat(completedResponse.getBody()).isNotNull();

        // Get not completed
        String notCompletedURL = "http://localhost:" + port + "/todos/getCompleted?isCompleted=false";
        ResponseEntity<Response> notCompletedResponse = restTemplate.exchange(notCompletedURL, HttpMethod.GET, null, new ParameterizedTypeReference<Response>() {
        });
        assertThat(notCompletedResponse.getBody()).isNotNull();
    }

    @Test
    void clearAllToDos() throws IOException {
        // Create multiple ToDos
        String url = "http://localhost:" + port + "/todos/createMultipleToDos";
        restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(getToDoList()), new ParameterizedTypeReference<List<ToDo>>() {
        });

        // Clear all
        String clearURL = "http://localhost:" + port + "/todos/clearAll";
        ResponseEntity<String> clearResponse = restTemplate.exchange(clearURL, HttpMethod.DELETE, null, String.class);
        assertThat(clearResponse.getStatusCode()).isEqualTo(HttpStatus.ACCEPTED);

        // Clear again (should return NO_CONTENT)
        ResponseEntity<String> clearAgainResponse = restTemplate.exchange(clearURL, HttpMethod.DELETE, null, String.class);
        assertThat(clearAgainResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    @Test
    void countToDos() throws IOException {
        // Create multiple ToDos
        String url = "http://localhost:" + port + "/todos/createMultipleToDos";
        restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(getToDoList()), new ParameterizedTypeReference<List<ToDo>>() {
        });

        // Count
        String countURL = "http://localhost:" + port + "/todos/count";
        ResponseEntity<Response> countResponse = restTemplate.getForEntity(countURL, Response.class);
        Assertions.assertNotNull(countResponse.getBody());
        assertThat(countResponse.getBody().getSize()).isEqualTo(10L);
    }

    @Test
    void completeToDoById() throws IOException {
        // Create a ToDo
        String url = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<Response> response = restTemplate.postForEntity(url, requestBody, Response.class);

        // Complete the ToDo
        Assertions.assertNotNull(response.getBody());
        Long id = response.getBody().getToDo().getId();

        String completeURL = "http://localhost:" + port + "/todos/complete?id=" + id;
        ResponseEntity<Response> completeResponse = restTemplate.getForEntity(completeURL, Response.class);
        assertThat(completeResponse.getBody()).isNotNull();
        assertThat(completeResponse.getBody().getToDo().isCompleted()).isTrue();
    }

    private void assertMultipleToDoListRecords(ResponseEntity<List<ToDo>> response) throws IOException {
        List<ToDo> toDoList = response.getBody();
        assertThat(toDoList).isNotNull();
        assertThat(toDoList).size().isEqualTo(10);
        assertThat(toDoList).hasSameSizeAs(getToDoList());
        assertThat(toDoList).allMatch(receivedObj -> {
            try {
                return getToDoList().stream().anyMatch(sentObj ->
                        sentObj.getTitle().equals(receivedObj.getTitle()) &&
                                sentObj.getDescription().equals(receivedObj.getDescription()) &&
                                sentObj.isCompleted() == receivedObj.isCompleted());
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void assertMultipleRecords(ResponseEntity<Response> response) throws IOException {
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getSize()).isEqualTo(10);
        assertThat(response.getBody().getTodos()).isNotNull();

        List<ToDo> expectedList = getToDoList();
        assertThat(response.getBody().getTodos()).hasSameSizeAs(expectedList);
        assertThat(response.getBody().getTodos()).allMatch(receivedObj ->
                expectedList.stream().anyMatch(sentObj ->
                        sentObj.getTitle().equals(receivedObj.getTitle()) &&
                                sentObj.getDescription().equals(receivedObj.getDescription()) &&
                                sentObj.isCompleted() == receivedObj.isCompleted()
                )
        );
    }

    private void assertSingleRecord(ToDo requestBody, ResponseEntity<Response> response, Long createdId) {
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody().getToDo()).getDescription()).isEqualTo(requestBody.getDescription());
        assertThat(Objects.requireNonNull(response.getBody().getToDo()).getTitle()).isEqualTo(requestBody.getTitle());
        assertThat(Objects.requireNonNull(response.getBody().getToDo()).getId()).isEqualTo(createdId);
    }

    private void assertSingleToDoRecord(ToDo updateRequestBody, ResponseEntity<ToDo> updatedResponse, Long createdId) {
        assertThat(updatedResponse.getBody()).isNotNull();
        assertThat(updatedResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(updatedResponse.getBody()).getDescription()).isEqualTo(updateRequestBody.getDescription());
        assertThat(Objects.requireNonNull(updatedResponse.getBody()).getTitle()).isEqualTo(updateRequestBody.getTitle());
        assertThat(Objects.requireNonNull(updatedResponse.getBody()).getId()).isEqualTo(createdId);
    }


    private List<ToDo> getToDoList() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(resource.getFile(), new TypeReference<List<ToDo>>() {
        });
    }
}
