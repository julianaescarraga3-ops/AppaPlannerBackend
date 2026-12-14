package com.miplanner.backend;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {
    private final TaskRepository tasks;

    public TaskController(TaskRepository tasks) {
        this.tasks = tasks;
    }

    @GetMapping
    public List<Task> list() {
        return tasks.findAll(Sort.by("id"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody Task input) {
        Task task = new Task();
        copyFields(input, task);
        return tasks.save(task);
    }

    @PutMapping("/{id}")
    @Transactional
    public Task update(@PathVariable Long id, @Valid @RequestBody Task input) {
        Task task = findTask(id);
        copyFields(input, task);
        return tasks.save(task);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        tasks.delete(findTask(id));
    }

    private Task findTask(Long id) {
        return tasks.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "La tarea no existe"));
    }

    private void copyFields(Task input, Task task) {
        task.setName(input.getName());
        task.setDescription(input.getDescription());
        task.setDueDate(input.getDueDate());
        task.setStatus(input.getStatus());
    }
}
