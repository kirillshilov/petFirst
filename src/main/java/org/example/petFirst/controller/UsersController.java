package org.example.petFirst.controller;

import lombok.RequiredArgsConstructor;
import org.example.petFirst.model.UserDTO;
import org.example.petFirst.service.interfaces.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("api/users")
public class UsersController {
    private final UserService userService;
    @GetMapping()
    public List<UserDTO> getAllUsers (){
       return userService.getAllUsers();
    }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser (@PathVariable String id){
         userService.deleteUser(id);
    }
}
