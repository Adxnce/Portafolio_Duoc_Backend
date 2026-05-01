package cl.backend.campusconnect.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import cl.backend.campusconnect.service.AbilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/abilities")
@Tag(name = "Abilities", description = "Endpoints de gestión de habilidades")
public class AbilityController {

    @Autowired
    private AbilityService abilityService;

    @GetMapping
    @Operation(summary = "Listar habilidades", description = "Obtener todas las habilidades disponibles")
    public ResponseEntity<?> getAllAbilities() {
        return abilityService.getAllAbilities();
    }

}
