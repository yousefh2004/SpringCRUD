package com.example.springOne.service;

import com.example.springOne.model.AppUser;
import com.example.springOne.model.Task;
import com.example.springOne.repository.TaskRepository;
import com.example.springOne.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public List<Task> getAllTasks(String username) {
        log.info("Fetching tasks for {}", username);
        return taskRepository.findByUserUsername(username);
    }

    public Task getTaskById(Long id, String username) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (!task.getUser().getUsername().equals(username)) {
            throw new AccessDeniedException("You do not own this task.");
        }

        return task;
    }

    public Task createTask(Task task, String username) {

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        task.setUser(user);

        return taskRepository.save(task);
    }

    public Task updateTask(Long id, Task taskDetails, String username) {

        Task task = getTaskById(id, username);

        task.setTitle(taskDetails.getTitle());
        task.setDescription(taskDetails.getDescription());
        task.setCompleted(taskDetails.isCompleted());

        return taskRepository.save(task);
    }

    public void deleteTask(Long id, String username) {

        Task task = getTaskById(id, username);

        taskRepository.delete(task);
    }
}