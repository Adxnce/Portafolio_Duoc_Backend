package cl.backend.campusconnect.service;

import org.springframework.http.ResponseEntity;

import cl.backend.campusconnect.dto.UpdateUserRequestDTO;

public interface UserService {

    ResponseEntity<?> getAllUsers();

    ResponseEntity<?> getUserById(Integer id);

    ResponseEntity<?> updateUser(Integer id, UpdateUserRequestDTO request);

    ResponseEntity<?> deleteUser(Integer id);

}
