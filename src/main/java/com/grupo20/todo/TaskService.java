package com.grupo20.todo;

import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task create(Task task) {
        task.setId(null); // el id siempre lo asigna la base de datos
        return repository.save(task);
    }

    public Task update(Long id, Task changes) {
        Task task = findById(id);
        task.setTitle(changes.getTitle());
        task.setDescription(changes.getDescription());
        task.setCompleted(changes.isCompleted());
        return repository.save(task);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }
}
