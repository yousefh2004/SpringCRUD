package com.example.springOne.controller;

import com.example.springOne.model.Task;
import com.example.springOne.repository.OffsetBasedPageRequest;
import com.example.springOne.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Page;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService taskService;

    @GetMapping
    public Page<Task> getTasks(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(required = false) Boolean completed,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            @RequestParam(required = false) Integer offset,
            @RequestParam(required = false) Integer limit,
            @RequestParam(defaultValue = "id") String sort,
            @RequestParam(defaultValue = "asc") String direction
    ) {
        return taskService.getTasks(
                user.getUsername(),
                keyword,
                completed,
                page, size, offset, limit,
                sort,
                direction
        );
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