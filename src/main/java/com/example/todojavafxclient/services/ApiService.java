package com.example.todojavafxclient.services;

import com.example.todojavafxclient.models.Todo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.example.todojavafxclient.models.Category;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;


public class ApiService {

    private static final String BASE_URL = "http://localhost:5000";
    private final HttpClient client = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();
    private String token;

    public boolean isAuthenticated() {
        if (token == null) {
            return false;
        }
        if (token.equals("")) {
            return false;
        }
        return true;
    }

    public boolean authenticate(String username, String password) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/authenticate"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 200) {
            token = mapper.readTree(response.body()).get("jwtToken").asText();
            return true;
        }
        return false;
    }

    public List<Todo> getAllTodos() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/todos"))
                .header("Authorization", "Bearer " + token)
                .GET()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new RuntimeException("Load todos failed: " + response.statusCode() + " " + response.body());
        }

        Todo[] todoArray = mapper.readValue(response.body(), Todo[].class);
        List<Todo> todoList = new java.util.ArrayList<Todo>();
        int i;
        for (i = 0; i < todoArray.length; i++) {
            todoList.add(todoArray[i]);
        }
        return todoList;
    }

    public Todo createTodo(String task) throws Exception {
        String safeTask = task.replace("\\", "\\\\").replace("\"", "\\\"");
        String body = "{\"task\":\"" + safeTask + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/todos"))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new RuntimeException("Create todo failed: " + response.statusCode() + " " + response.body());
        }

        if (response.body() == null || response.body().trim().equals("")) {
            return null;
        }

        return mapper.readValue(response.body(), Todo.class);
    }

    public Todo updateTodo(long id, String task) throws Exception {
        String safeTask = task.replace("\\", "\\\\").replace("\"", "\\\"");
        String body = "{\"task\":\"" + safeTask + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/todos/" + id))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new RuntimeException("Update todo failed: " + response.statusCode() + " " + response.body());
        }

        if (response.body() == null || response.body().trim().equals("")) {
            return null;
        }

        return mapper.readValue(response.body(), Todo.class);
    }


        public void deleteTodo(long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/todos/" + id))
                .header("Authorization", "Bearer " + token)
                .DELETE()
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 400) {
            throw new RuntimeException("Delete todo failed: " + response.statusCode() + " " + response.body());
        }
    }

    public List<Category> getAllCategories() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/categories"))
                .GET()
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new RuntimeException("Load categories failed: " + response.statusCode() + " " + response.body());
        }
        Category[] categoryArray = mapper.readValue(response.body(), Category[].class);
        List<Category> categoryList = new java.util.ArrayList<Category>();
        for (int i = 0; i < categoryArray.length; i++) {
            categoryList.add(categoryArray[i]);
        }
        return categoryList;
    }

    public void createCategory(String name, String description) throws Exception {
        String safeName = name.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeDesc = description.replace("\\", "\\\\").replace("\"", "\\\"");
        String body = "{\"name\":\"" + safeName + "\",\"description\":\"" + safeDesc + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/categories"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new RuntimeException("Create category failed: " + response.statusCode() + " " + response.body());
        }
    }

    public void updateCategory(Long id, String name, String description) throws Exception {
        String safeName = name.replace("\\", "\\\\").replace("\"", "\\\"");
        String safeDesc = description.replace("\\", "\\\\").replace("\"", "\\\"");
        String body = "{\"name\":\"" + safeName + "\",\"description\":\"" + safeDesc + "\"}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/categories/" + id))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new RuntimeException("Update category failed: " + response.statusCode() + " " + response.body());
        }
    }

    public void deleteCategory(Long id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "/categories/" + id))
                .DELETE()
                .build();
        client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}