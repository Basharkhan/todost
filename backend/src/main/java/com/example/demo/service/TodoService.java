package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.TodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Todo;
import com.example.demo.repository.TodoRepository;

@Service
@Transactional
public class TodoService {

    @Autowired
    private TodoRepository repository;

    public List<TodoResponse> getAllTodos() {
        return repository.findAll().stream()
                .map(TodoResponse::from)
                .toList();
    }

    public TodoResponse createTodo(TodoRequest todoRequest) {
        Todo todo = new Todo(
                todoRequest.title(),
                todoRequest.description(),
                todoRequest.completed());
        return TodoResponse.from(repository.save(todo));
    }

    public TodoResponse updateTodo(Long id, TodoRequest todoRequest) {
        Todo todo = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Todo", "id", id));

        todo.setTitle(todoRequest.title());
        todo.setDescription(todoRequest.description());
        todo.setCompleted(todoRequest.completed());

        return TodoResponse.from(todo);
    }

    public void deleteTodo(Long id) {
        repository.deleteById(id);
    }
}
