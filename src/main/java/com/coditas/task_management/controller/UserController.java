package com.coditas.task_management.controller;

import com.coditas.task_management.entity.User;
import com.coditas.task_management.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Things to do
// Same user in post request error handling
// Avoid returning password in response
// remove id and timestamps field from the swagger response body

@RestController
public class UserController {

    private UserService userService;
    private ObjectMapper objectMapper;

    @Autowired
    public UserController(UserService userService, ObjectMapper objectMapper) {
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @GetMapping("/users")
    public List<User> findAll(){
        return userService.findAll();
    }

    @GetMapping("users/{userId}")
    public User getUser(@PathVariable Long userId){

        User user = userService.findById(userId);

        if(user == null){
            throw new RuntimeException("User id: " + userId + " not found");
        }

        return user;
    }

    @PostMapping("/users")
    public User addUser(@RequestBody User user){

        user.setId(null); // to force a save of new item ... instead of update

        User dbUser = userService.save(user);

        return dbUser;
    }

    @PutMapping("/users")
    public User updateUser(@RequestBody User user){
        User dbUser = userService.save(user);

        return dbUser;
    }

    @PatchMapping("/users/{userId}")
    public User patchUser(@PathVariable Long userId, @RequestBody Map<String, Object> patchPayload){

        User tempUser = userService.findById(userId);

        if(tempUser == null){
            throw new RuntimeException("User id: " + userId + " not found");
        }

        User patchedUser = apply(patchPayload, tempUser);

        User dbUser = userService.save(patchedUser);

        return dbUser;
    }

    private User apply(Map<String, Object> patchPayload, User tempUser) {
        // Convert user object to a JSON object node
        ObjectNode userNode = objectMapper.convertValue(tempUser, ObjectNode.class);

        // Convert the patchPayload to a JSON object node
        ObjectNode patchNode = objectMapper.convertValue(patchPayload, ObjectNode.class);

        // Merge the patch updates into the user node
        userNode.setAll(patchNode);

        // Convert object node back to User object
        return objectMapper.convertValue(userNode, User.class);
    }

    @DeleteMapping("/users/{userId}")
    public String deleteUser(@PathVariable Long userId){
        User user = userService.findById(userId);

        if(user == null){
            throw new RuntimeException("User id: " + userId + " not found");
        }

        userService.deleteById(userId);

        return "Deleted user id: " + userId;
    }
}
