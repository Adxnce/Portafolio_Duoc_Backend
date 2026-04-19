package cl.backend.campusconnect.service;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import cl.backend.campusconnect.dto.UpdateUserRequestDTO;
import cl.backend.campusconnect.dto.UserResponseDTO;
import cl.backend.campusconnect.model.UserEntity;
import cl.backend.campusconnect.repository.UserRepository;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public ResponseEntity<?> getAllUsers() {
        List<UserResponseDTO> users = userRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(users);
    }

    @Override
    public ResponseEntity<?> getUserById(Integer id) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }
        return ResponseEntity.ok(toResponseDTO(userOpt.get()));
    }

    @Override
    public ResponseEntity<?> updateUser(Integer id, UpdateUserRequestDTO request) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }

        UserEntity user = userOpt.get();

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            String emailNormalized = request.getEmail().toLowerCase();
            Optional<UserEntity> existing = userRepository.findByEmail(emailNormalized);
            if (existing.isPresent() && !existing.get().getId().equals(id)) {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("message", "El email ya está en uso"));
            }
            user.setEmail(emailNormalized);
        }
        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }
        if (request.getLastName() != null && !request.getLastName().isBlank()) {
            user.setLastName(request.getLastName());
        }
        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(request.getRole());
        }
        if (request.getState() != null) {
            user.setState(request.getState());
        }

        user.setUpdatedAt(OffsetDateTime.now(ZoneId.of("America/Santiago")));
        userRepository.save(user);

        return ResponseEntity.ok(toResponseDTO(user));
    }

    @Override
    public ResponseEntity<?> deleteUser(Integer id) {
        Optional<UserEntity> userOpt = userRepository.findById(id);
        if (userOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }

        UserEntity user = userOpt.get();
        user.setState(false);
        user.setUpdatedAt(OffsetDateTime.now(ZoneId.of("America/Santiago")));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("message", "Usuario desactivado correctamente"));
    }

    private UserResponseDTO toResponseDTO(UserEntity user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .lastName(user.getLastName())
                .role(user.getRole())
                .state(user.getState())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

}
