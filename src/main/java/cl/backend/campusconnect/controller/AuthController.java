package cl.backend.campusconnect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.backend.campusconnect.dto.LoginRequestDTO;
import cl.backend.campusconnect.dto.RegisterRequestDTO;
import cl.backend.campusconnect.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Auth", description = "Endpoints de autenticación")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Inicio de sesión", description = "Iniciar sesión en el sistema")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO request) {
        return authService.login(request);
    }

    @PostMapping("/register")
    @Operation(summary = "Registro de usuario", description = "Registrar un nuevo usuario")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDTO request) {
        return authService.register(request);
    }

}
