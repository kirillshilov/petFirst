package org.example.petFirst.service.interfaces;

import org.example.petFirst.model.ResponseIdDTO;
import org.example.petFirst.model.UserDTO;

import java.util.List;

public interface UserService {
    List<UserDTO> getAllUsers ();
    void deleteUser(String userId);
}
