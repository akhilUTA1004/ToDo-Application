package com.example.todoApplication.controller;

import com.example.todoApplication.entity.ToDo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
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
import org.springframework.test.annotation.DirtiesContext;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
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
        ResponseEntity<ToDo> response = restTemplate.postForEntity(createURL, requestBody, ToDo.class);
        assertSingleRecord(requestBody, response);

        // Delete existing record in DB
        String deleteURL = "http://localhost:" + port + "/todos/delete?id=" + Objects.requireNonNull(response.getBody()).getId();
        ResponseEntity<Void> deletedResponse = restTemplate.exchange(deleteURL, HttpMethod.DELETE, null, Void.class);
        assertThat(deletedResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        // Delete non-existing record in DB
        String delete2URL = "http://localhost:" + port + "/todos/delete?id=" + Objects.requireNonNull(response.getBody()).getId();
        ResponseEntity<String> delete2Response = restTemplate.exchange(delete2URL, HttpMethod.DELETE, null, String.class);
        assertThat(delete2Response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(delete2Response.getBody()).containsPattern("ToDo with ID \\d+ not found.");
    }

    @Test
    void createToDoRecordAndGetById() throws IOException {
        // Set one record in DB
        String url = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<ToDo> response = restTemplate.postForEntity(url, requestBody, ToDo.class);
        assertSingleRecord(requestBody, response);

        // check using GetByID
        String getByIdURL = "http://localhost:" + port + "/todos/get?id=" + Objects.requireNonNull(response.getBody()).getId();
        ResponseEntity<ToDo> getByIdResponse = restTemplate.getForEntity(getByIdURL, ToDo.class);
        assertSingleRecord(requestBody, getByIdResponse);
    }

    @Test
    void createdMultipleAndGetAllToDos() throws IOException {
        // Sending multiple records in DB
        String url = "http://localhost:" + port + "/todos/createMultipleToDos";
        ResponseEntity<List<ToDo>> response = restTemplate.exchange(url, HttpMethod.POST, new HttpEntity<>(getToDoList()), new ParameterizedTypeReference<List<ToDo>>() {});
        assertMultipleRecords(response);

        // fetching all records from DB
        String getAllURL = "http://localhost:" + port + "/todos/getAll";
        ResponseEntity<List<ToDo>> getAllResponse = restTemplate.exchange(getAllURL, HttpMethod.GET, null, new ParameterizedTypeReference<List<ToDo>>() {});
        assertMultipleRecords(getAllResponse);
    }

    @Test
    void updateExistingToDoRecord() throws IOException {
        // create a record in DB
        String url = "http://localhost:" + port + "/todos/create";
        ToDo requestBody = getToDoList().getFirst();
        ResponseEntity<ToDo> response = restTemplate.postForEntity(url, requestBody, ToDo.class);
        assertSingleRecord(requestBody, response);

        //update record in DB
        String updateURL = "http://localhost:" + port + "/todos/update?id=" + Objects.requireNonNull(response.getBody()).getId();
        ToDo updateRequestBody = getToDoList().getLast();
        ResponseEntity<ToDo> updatedResponse = restTemplate.exchange(updateURL,HttpMethod.PUT, new HttpEntity<>(updateRequestBody), ToDo.class);
        assertThat(response.getBody().getId()).isEqualTo(Objects.requireNonNull(updatedResponse.getBody()).getId());
        assertSingleRecord(updateRequestBody, updatedResponse);
    }

    private void assertMultipleRecords(ResponseEntity<List<ToDo>> response) throws IOException {
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody()).size().isEqualTo(10);
        assertThat(response.getBody()).hasSameSizeAs(getToDoList());
        assertThat(response.getBody()).allMatch(receivedObj -> {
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

    private void assertSingleRecord(ToDo requestBody, ResponseEntity<ToDo> response) {
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(Objects.requireNonNull(response.getBody()).getDescription()).isEqualTo(requestBody.getDescription());
        assertThat(Objects.requireNonNull(response.getBody()).getTitle()).isEqualTo(requestBody.getTitle());
        assertThat(Objects.requireNonNull(response.getBody()).getId()).isEqualTo(1);
    }


    private List<ToDo> getToDoList() throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        return objectMapper.readValue(resource.getFile(), new TypeReference<List<ToDo>>() {
        });
    }
}
