package com.example.springOne.controller;

import com.example.springOne.model.Task;
import com.example.springOne.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public List<Task> getAllTasks(@AuthenticationPrincipal UserDetails user) {
        return taskService.getAllTasks(user.getUsername());
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails user) {

        return taskService.getTaskById(id, user.getUsername());
    }

    @PostMapping
    public Task createTask(@AuthenticationPrincipal UserDetails user,
                           @Valid @RequestBody Task task) {

        return taskService.createTask(task, user.getUsername());
    }

    @PutMapping("/{id}")
    public Task updateTask(@PathVariable Long id,
                           @Valid @RequestBody Task task,
                           @AuthenticationPrincipal UserDetails user) {

        return taskService.updateTask(id, task, user.getUsername());
    }

    @DeleteMapping("/{id}")
    public void deleteTask(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails user) {

        taskService.deleteTask(id, user.getUsername());
    }
}