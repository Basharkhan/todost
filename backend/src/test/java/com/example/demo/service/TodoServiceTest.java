package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.TodoRequest;
import com.example.demo.dto.TodoResponse;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.model.Todo;
import com.example.demo.repository.TodoRepository;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private TodoRepository repository;

    @InjectMocks
    private TodoService service;

    @Test
    void getAllTodos_shouldReturnMappedResponses() {
        Todo firstTodo = createTodo(1L, "Buy milk", "2 liters", false);
        Todo secondTodo = createTodo(2L, "Read book", "", true);

        when(repository.findAll()).thenReturn(List.of(firstTodo, secondTodo));

        List<TodoResponse> result = service.getAllTodos();

        assertEquals(2, result.size());
        assertEquals(new TodoResponse(1L, "Buy milk", "2 liters", false), result.get(0));
        assertEquals(new TodoResponse(2L, "Read book", "", true), result.get(1));
    }

    @Test
    void createTodo_shouldPersistAndReturnMappedResponse() {
        TodoRequest request = new TodoRequest("Buy milk", "2 liters", false);
        Todo savedTodo = createTodo(1L, "Buy milk", "2 liters", false);

        when(repository.save(any(Todo.class))).thenReturn(savedTodo);

        TodoResponse result = service.createTodo(request);

        assertEquals(new TodoResponse(1L, "Buy milk", "2 liters", false), result);
        verify(repository).save(any(Todo.class));
    }

    @Test
    void updateTodo_shouldUpdateEntityAndReturnMappedResponseWithoutSaving() {
        Todo existingTodo = createTodo(1L, "Old title", "Old description", false);
        TodoRequest request = new TodoRequest("New title", "New description", true);

        when(repository.findById(1L)).thenReturn(Optional.of(existingTodo));

        TodoResponse result = service.updateTodo(1L, request);

        assertEquals(new TodoResponse(1L, "New title", "New description", true), result);
        assertEquals("New title", existingTodo.getTitle());
        assertEquals("New description", existingTodo.getDescription());
        assertTrue(existingTodo.isCompleted());
        verify(repository, never()).save(any(Todo.class));
    }

    @Test
    void updateTodo_shouldThrowWhenTodoDoesNotExist() {
        TodoRequest request = new TodoRequest("New title", "New description", true);

        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.updateTodo(99L, request));

        assertEquals("Todo not found with id : '99'", exception.getMessage());
    }

    @Test
    void deleteTodo_shouldDelegateToRepository() {
        service.deleteTodo(1L);

        verify(repository).deleteById(1L);
    }

    private Todo createTodo(Long id, String title, String description, boolean completed) {
        Todo todo = new Todo(title, description, completed);
        todo.setId(id);
        return todo;
    }
}
