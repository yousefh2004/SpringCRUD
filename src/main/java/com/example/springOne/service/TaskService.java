package com.example.springOne.service;

import com.example.springOne.model.AppUser;
import com.example.springOne.model.Task;
import com.example.springOne.repository.OffsetBasedPageRequest;
import com.example.springOne.repository.TaskRepository;
import com.example.springOne.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class TaskService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("id", "title", "completed", "version");

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;

    public Page<Task> getTasks(
            String username,
            String keyword,
            Boolean completed,
            Integer page,
            Integer size,
            Integer offset,
            Integer limit,
            String sortBy,
            String direction
    ) {
        Sort sort = buildSort(sortBy, direction);
        Pageable pageable = buildPageable(page, size, offset, limit, sort);

        boolean hasKeyword = keyword != null && !keyword.isBlank();
        boolean hasCompleted = completed != null;

        if (hasKeyword && hasCompleted) {
            return taskRepository.findByUsernameAndKeywordAndCompleted(username, keyword, completed, pageable);
        }
        if (hasKeyword) {
            return taskRepository.findByUsernameAndKeyword(username, keyword, pageable);
        }
        if (hasCompleted) {
            return taskRepository.findByUsernameAndCompleted(username, completed, pageable);
        }
        return taskRepository.findByUsername(username, pageable);
    }

    private Sort buildSort(String sortBy, String direction) {
        String field = ALLOWED_SORT_FIELDS.contains(sortBy) ? sortBy : "id";
        return direction.equalsIgnoreCase("desc")
                ? Sort.by(field).descending()
                : Sort.by(field).ascending();
    }

    private Pageable buildPageable(Integer page, Integer size, Integer offset, Integer limit, Sort sort) {
        if (offset != null && limit != null) {
            return new OffsetBasedPageRequest(offset, limit, sort);
        }
        int p = page != null ? page : 0;
        int s = size != null ? size : 10;
        return PageRequest.of(p, s, sort);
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