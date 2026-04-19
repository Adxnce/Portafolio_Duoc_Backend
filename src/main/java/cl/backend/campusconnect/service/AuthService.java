package cl.backend.campusconnect.service;

import org.springframework.http.ResponseEntity;

import cl.backend.campusconnect.dto.LoginRequestDTO;
import cl.backend.campusconnect.dto.RegisterRequestDTO;

public interface AuthService {

    ResponseEntity<?> login(LoginRequestDTO request);

    ResponseEntity<?> register(RegisterRequestDTO request, String role);

}
