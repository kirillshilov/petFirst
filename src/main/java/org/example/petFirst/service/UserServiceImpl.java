package org.example.petFirst.service;

import lombok.RequiredArgsConstructor;
import org.example.petFirst.model.ResponseIdDTO;
import org.example.petFirst.model.User;
import org.example.petFirst.model.UserDTO;
import org.example.petFirst.repository.UserRepository;
import org.example.petFirst.service.interfaces.UserService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public List<UserDTO> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map(
                        u -> UserDTO.builder()
                                .id(u.getId())
                                .username(u.getUsername())
                                .role(u.getRole())
                                .build()
                )
                .toList();
    }

    @Override
    public void deleteUser(String userId) {
        userRepository.deleteById(userId);
    }
}
