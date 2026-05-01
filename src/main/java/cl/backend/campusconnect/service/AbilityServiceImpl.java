package cl.backend.campusconnect.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.campusconnect.dto.AbilityProfileRequestDTO;
import cl.backend.campusconnect.dto.AbilityProfileResponseDTO;
import cl.backend.campusconnect.dto.AbilityResponseDTO;
import cl.backend.campusconnect.model.AbilityProfileEntity;
import cl.backend.campusconnect.model.AbilityEntity;
import cl.backend.campusconnect.model.Level;
import cl.backend.campusconnect.repository.AbilityProfileRepository;
import cl.backend.campusconnect.repository.HabilityRepository;
import cl.backend.campusconnect.repository.ProfileRepository;

@Service
public class AbilityServiceImpl implements AbilityService {

    @Autowired
    private HabilityRepository habilityRepository;

    @Autowired
    private AbilityProfileRepository abilityProfileRepository;

    @Autowired
    private ProfileRepository profileRepository;

    @Override
    public ResponseEntity<?> getAllAbilities() {
        List<AbilityResponseDTO> abilities = habilityRepository.findAll().stream()
                .map(h -> AbilityResponseDTO.builder()
                        .id(h.getId())
                        .name(h.getName())
                        .build())
                .collect(Collectors.toList());
        return ResponseEntity.ok(abilities);
    }

    @Override
    public ResponseEntity<?> addAbilityToProfile(Integer profileId, AbilityProfileRequestDTO request) {
        if (!profileRepository.existsById(profileId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }

        if (request.getAbilityId() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "El campo abilityId es obligatorio"));
        }

        if (!habilityRepository.existsById(request.getAbilityId())) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Habilidad no encontrada"));
        }

        if (abilityProfileRepository.existsByProfileIdAndAbilityId(profileId, request.getAbilityId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "El perfil ya tiene asignada esta habilidad"));
        }

        Level level;
        try {
            level = Level.valueOf(request.getLevel().toUpperCase());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Nivel inválido. Los valores permitidos son: BASICO, INTERMEDIO, AVANZADO"));
        }

        AbilityEntity hability = habilityRepository.findById(request.getAbilityId()).get();

        AbilityProfileEntity entity = AbilityProfileEntity.builder()
                .profileId(profileId)
                .abilityId(request.getAbilityId())
                .level(level)
                .build();

        AbilityProfileEntity saved = abilityProfileRepository.save(entity);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                AbilityProfileResponseDTO.builder()
                        .id(saved.getId())
                        .abilityId(saved.getAbilityId())
                        .abilityName(hability.getName())
                        .level(saved.getLevel().name())
                        .build());
    }

    @Override
    @Transactional
    public ResponseEntity<?> removeAbilityFromProfile(Integer profileId, Integer abilityId) {
        if (!profileRepository.existsById(profileId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }

        if (!habilityRepository.existsById(abilityId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Habilidad no encontrada"));
        }

        if (!abilityProfileRepository.existsByProfileIdAndAbilityId(profileId, abilityId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "El perfil no tiene asignada esta habilidad"));
        }

        abilityProfileRepository.deleteByProfileIdAndAbilityId(profileId, abilityId);
        return ResponseEntity.ok(Map.of("message", "Habilidad eliminada del perfil correctamente"));
    }

}
