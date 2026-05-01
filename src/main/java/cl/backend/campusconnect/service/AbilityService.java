package cl.backend.campusconnect.service;

import org.springframework.http.ResponseEntity;

import cl.backend.campusconnect.dto.AbilityProfileRequestDTO;

public interface AbilityService {

    ResponseEntity<?> getAllAbilities();

    ResponseEntity<?> addAbilityToProfile(Integer profileId, AbilityProfileRequestDTO request);

    ResponseEntity<?> removeAbilityFromProfile(Integer profileId, Integer abilityId);

}
