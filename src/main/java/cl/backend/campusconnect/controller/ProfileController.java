package cl.backend.campusconnect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.backend.campusconnect.dto.ProfileRequestDTO;
import cl.backend.campusconnect.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/profiles")
@Tag(name = "Profiles", description = "Endpoints de gestión de perfiles")
public class ProfileController {

    @Autowired
    private ProfileService profileService;

    @GetMapping
    @Operation(summary = "Listar perfiles", description = "Obtener todos los perfiles")
    public ResponseEntity<?> getAllProfiles() {
        return profileService.getAllProfiles();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener perfil", description = "Obtener un perfil por su ID")
    public ResponseEntity<?> getProfileById(@PathVariable Integer id) {
        return profileService.getProfileById(id);
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Obtener perfil por usuario", description = "Obtener el perfil de un usuario específico")
    public ResponseEntity<?> getProfileByUserId(@PathVariable Integer userId) {
        return profileService.getProfileByUserId(userId);
    }

    @PostMapping("/user/{userId}")
    @Operation(summary = "Crear perfil", description = "Crear un perfil para un usuario existente")
    public ResponseEntity<?> createProfile(@PathVariable Integer userId, @RequestBody ProfileRequestDTO request) {
        return profileService.createProfile(userId, request);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar perfil", description = "Actualizar los datos de un perfil")
    public ResponseEntity<?> updateProfile(@PathVariable Integer id, @RequestBody ProfileRequestDTO request) {
        return profileService.updateProfile(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar perfil", description = "Eliminar un perfil")
    public ResponseEntity<?> deleteProfile(@PathVariable Integer id) {
        return profileService.deleteProfile(id);
    }

}
