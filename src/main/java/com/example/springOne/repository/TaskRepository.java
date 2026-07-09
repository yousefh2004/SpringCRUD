package com.example.springOne.repository;

import com.example.springOne.model.Task;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query("""
            SELECT t
            FROM Task t
            WHERE t.user.username = :username
            """)
    Page<Task> findByUsername(
            @Param("username") String username,
            Pageable pageable
    );


    @Query("""
            SELECT t
            FROM Task t
            WHERE t.user.username = :username
            AND t.completed = :completed
            """)
    Page<Task> findByUsernameAndCompleted(
            @Param("username") String username,
            @Param("completed") Boolean completed,
            Pageable pageable
    );


    @Query("""
            SELECT t
            FROM Task t
            WHERE t.user.username = :username
            AND (
                    LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Task> findByUsernameAndKeyword(
            @Param("username") String username,
            @Param("keyword") String keyword,
            Pageable pageable
    );


    @Query("""
            SELECT t
            FROM Task t
            WHERE t.user.username = :username
            AND t.completed = :completed
            AND (
                    LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                 OR LOWER(t.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            """)
    Page<Task> findByUsernameAndKeywordAndCompleted(
            @Param("username") String username,
            @Param("keyword") String keyword,
            @Param("completed") Boolean completed,
            Pageable pageable
    );

}