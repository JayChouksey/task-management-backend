package com.coditas.task_management.controller;

import com.coditas.task_management.entity.Task;
import com.coditas.task_management.entity.User;
import com.coditas.task_management.service.TaskService;
import com.coditas.task_management.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
public class TaskController {
    private TaskService taskService;
    private ObjectMapper objectMapper;

    @Autowired
    public TaskController(TaskService taskService, ObjectMapper objectMapper) {
        this.taskService = taskService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/tasks")
    public List<Task> findAll(){
        return taskService.findAll();
    }

    @GetMapping("/tasks/user/{userId}")
    public List<Task> findUserTask(@PathVariable Long userId){
        return taskService.findAllByUserId(userId);
    }

    @GetMapping("tasks/{taskId}")
    public Task getTask(@PathVariable Long taskId){

        Task task = taskService.findById(taskId);

        if(task == null){
            throw new RuntimeException("Task id: " + taskId + " not found");
        }

        return task;
    }

    @PostMapping("/tasks")
    public Task addTask(@RequestBody Task task){

        task.setTaskId(null); // to force a save of new item ... instead of update

        Task dbTask = taskService.save(task);

        return dbTask;
    }

    @PutMapping("/tasks")
    public Task updateTask(@RequestBody Task task){
        Task dbTask = taskService.save(task);

        return dbTask;
    }

    @PatchMapping("/tasks/{taskId}")
    public Task patchTask(@PathVariable Long taskId, @RequestBody Map<String, Object> patchPayload){

        Task tempTask = taskService.findById(taskId);

        if(tempTask == null){
            throw new RuntimeException("Task id: " + taskId + " not found");
        }

        Task patchedTask = apply(patchPayload, tempTask);

        Task dbTask = taskService.save(patchedTask);

        return dbTask;
    }

    private Task apply(Map<String, Object> patchPayload, Task tempTask) {
        // Convert task object to a JSON object node
        ObjectNode taskNode = objectMapper.convertValue(tempTask, ObjectNode.class);

        // Convert the patchPayload to a JSON object node
        ObjectNode patchNode = objectMapper.convertValue(patchPayload, ObjectNode.class);

        // Merge the patch updates into the task node
        taskNode.setAll(patchNode);

        // Convert object node back to Task object
        return objectMapper.convertValue(taskNode, Task.class);
    }

    @DeleteMapping("/tasks/{taskId}")
    public String deleteTask(@PathVariable Long taskId){
        Task task = taskService.findById(taskId);

        if(task == null){
            throw new RuntimeException("Task id: " + taskId + " not found");
        }

        taskService.deleteById(taskId);

        return "Deleted user id: " + taskId;
    }

}
