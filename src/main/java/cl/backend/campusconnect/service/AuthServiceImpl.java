package cl.backend.campusconnect.service;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import cl.backend.campusconnect.dto.AuthResponseDTO;
import cl.backend.campusconnect.dto.LoginRequestDTO;
import cl.backend.campusconnect.dto.RegisterRequestDTO;
import cl.backend.campusconnect.model.ProfileEntity;
import cl.backend.campusconnect.model.SecurityUser;
import cl.backend.campusconnect.model.UserEntity;
import cl.backend.campusconnect.repository.ProfileRepository;
import cl.backend.campusconnect.repository.SecurityUserRepository;
import cl.backend.campusconnect.repository.UserRepository;
import jakarta.transaction.Transactional;

@Service
public class AuthServiceImpl implements AuthService {

    private static final Pattern PASSWORD_POLICY = Pattern.compile(
            "^(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&.,:;#(){}\\[\\]/\\\\\\-_=+])[A-Za-z\\d@$!%*?&.,:;#(){}\\[\\]/\\\\\\-_=+]{8,16}$");

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private SecurityUserRepository securityUserRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public ResponseEntity<?> login(LoginRequestDTO request) {

        long startTime = System.currentTimeMillis();
        long targetTime = 350;

        try {
            if (request.getEmail() == null || request.getPassword() == null ||
                    request.getEmail().isBlank() || request.getPassword().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("message", "Email y password no pueden venir vacíos."));
            }

            String emailNormalized = request.getEmail().toLowerCase();

            // Obtener o crear SecurityUser
            SecurityUser securityUser = securityUserRepository.findByUserEmail(emailNormalized)
                    .orElseGet(() -> {
                        SecurityUser newSec = SecurityUser.builder()
                                .userEmail(emailNormalized)
                                .failedAttempts(0)
                                .accountLocked(false)
                                .createdAt(OffsetDateTime.now(ZoneId.of("America/Santiago")))
                                .updatedAt(OffsetDateTime.now(ZoneId.of("America/Santiago")))
                                .build();
                        return securityUserRepository.save(newSec);
                    });

            // Verificar si la cuenta está bloqueada
            if (Boolean.TRUE.equals(securityUser.getAccountLocked())) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Cuenta bloqueada, por favor restablece tu contraseña."));
            }

            // Buscar usuario activo
            Optional<UserEntity> userOpt = userRepository.findByEmailAndStateTrue(emailNormalized);

            if (userOpt.isEmpty()) {
                // Verificar si existe pero está desactivado
                Optional<UserEntity> anyUser = userRepository.findByEmail(emailNormalized);
                if (anyUser.isPresent() && Boolean.FALSE.equals(anyUser.get().getState())) {
                    return ResponseEntity.status(HttpStatus.FORBIDDEN)
                            .body(Map.of("message", "Tu cuenta está desactivada. Por favor, comunícate con un administrador."));
                }
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Credenciales inválidas"));
            }

            UserEntity user = userOpt.get();

            // Validar contraseña
            if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                int failedAttempts = securityUser.getFailedAttempts() != null ? securityUser.getFailedAttempts() : 0;
                failedAttempts++;
                securityUser.setFailedAttempts(failedAttempts);
                securityUser.setUpdatedAt(OffsetDateTime.now(ZoneId.of("America/Santiago")));

                if (failedAttempts >= 3) {
                    securityUser.setAccountLocked(true);
                    securityUserRepository.save(securityUser);
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                            .body(Map.of("message",
                                    "Credenciales inválidas. Cuenta bloqueada por múltiples intentos fallidos. Por favor restablece tu contraseña."));
                }

                securityUserRepository.save(securityUser);
                int remaining = 3 - failedAttempts;
                String intentosTexto = remaining == 1 ? "intento restante" : "intentos restantes";
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Credenciales inválidas. Te quedan " + remaining + " " + intentosTexto + " antes de que se bloquee tu cuenta."));
            }

            // Verificar si la contraseña está expirada
            if (securityUser.getPasswordExpiresAt() != null &&
                    securityUser.getPasswordExpiresAt().isBefore(OffsetDateTime.now(ZoneId.of("America/Santiago")))) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("message", "Contraseña expirada, por favor restablece tu contraseña."));
            }

            // Resetear intentos fallidos
            securityUser.setFailedAttempts(0);
            securityUser.setUpdatedAt(OffsetDateTime.now(ZoneId.of("America/Santiago")));
            securityUserRepository.save(securityUser);

            String token = jwtService.getToken(user);

            AuthResponseDTO response = AuthResponseDTO.builder()
                    .token(token)
                    .email(user.getEmail())
                    .role(user.getRole())
                    .build();

            return ResponseEntity.ok(response);

        } finally {
            long elapsed = System.currentTimeMillis() - startTime;
            long waitTime = targetTime - elapsed;
            if (waitTime > 0) {
                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> register(RegisterRequestDTO request, String role) {

        // Validar rol
        java.util.Set<String> rolesPermitidos = java.util.Set.of("USER", "TEACHER", "MODERATOR", "ADMIN");
        if (role == null || !rolesPermitidos.contains(role.toUpperCase())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Rol inválido. Los roles permitidos son: USER, TEACHER, MODERATOR, ADMIN"));
        }
        String roleFinal = role.toUpperCase();

        // Validar política de contraseña
        if (request.getPassword() == null || !PASSWORD_POLICY.matcher(request.getPassword()).matches()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error",
                            "La contraseña no cumple con la política de seguridad. Debe tener entre 8 y 16 caracteres, al menos una mayúscula, un número y un carácter especial."));
        }

        String emailNormalized = request.getEmail().toLowerCase();

        // Verificar si el usuario ya existe
        if (userRepository.findByEmail(emailNormalized).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "El usuario ya existe"));
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneId.of("America/Santiago"));
        String passwordEncoded = passwordEncoder.encode(request.getPassword());

        UserEntity user = UserEntity.builder()
                .email(emailNormalized)
                .name(request.getName())
                .lastName(request.getLastName())
                .password(passwordEncoded)
                .role(roleFinal)
                .state(true)
                .createdAt(now)
                .updatedAt(now)
                .build();

        userRepository.save(user);

        // Crear perfil automáticamente al registrar
        ProfileEntity profile = ProfileEntity.builder()
                .idUser(user.getId())
                .firstName(request.getName())
                .lastName(request.getLastName())
                .build();
        profileRepository.save(profile);

        // Crear o actualizar SecurityUser
        OffsetDateTime expirationDate = now.plusMonths(2);
        Optional<SecurityUser> securityUserOpt = securityUserRepository.findByUserEmail(emailNormalized);
        if (securityUserOpt.isPresent()) {
            SecurityUser securityUser = securityUserOpt.get();
            securityUser.setPasswordLastChanged(now);
            securityUser.setPasswordExpiresAt(expirationDate);
            securityUser.setFailedAttempts(0);
            securityUser.setAccountLocked(false);
            securityUser.setUpdatedAt(now);
            securityUserRepository.save(securityUser);
        } else {
            SecurityUser securityUser = SecurityUser.builder()
                    .userEmail(emailNormalized)
                    .failedAttempts(0)
                    .accountLocked(false)
                    .passwordLastChanged(now)
                    .passwordExpiresAt(expirationDate)
                    .createdAt(now)
                    .updatedAt(now)
                    .build();
            securityUserRepository.save(securityUser);
        }

        return ResponseEntity.ok(Map.of("message", "Usuario registrado correctamente"));
    }

}
