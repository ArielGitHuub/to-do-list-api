package com.grupo20.todo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void createIgnoresClientId() {
        Task task = new Task("Estudiar", "CI/CD", false);
        task.setId(99L);
        when(repository.save(task)).thenReturn(task);

        Task result = service.create(task);

        assertNull(result.getId());
        verify(repository).save(task);
    }

    @Test
    void updateChangesAllFields() {
        Task existing = new Task("Antes", "a", false);
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Task result = service.update(1L, new Task("Después", "b", true));

        assertEquals("Después", result.getTitle());
        assertEquals("b", result.getDescription());
        assertTrue(result.isCompleted());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.findById(5L));
    }

    @Test
    void deleteMissingTaskDoesNotDelete() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.delete(5L));
        verify(repository, never()).delete(any());
    }
}
