package com.coditas.task_management.repository;

import com.coditas.task_management.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    @Query(value = "SELECT * FROM tasks WHERE user_id = :id", nativeQuery = true)
    List<Task> findTaskByUserId(@Param("id") Long id );
}
