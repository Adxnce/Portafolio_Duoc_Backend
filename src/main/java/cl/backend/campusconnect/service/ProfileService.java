package cl.backend.campusconnect.service;

import org.springframework.http.ResponseEntity;

import cl.backend.campusconnect.dto.AvailabilityRequestDTO;
import cl.backend.campusconnect.dto.ProfileRequestDTO;

public interface ProfileService {

    ResponseEntity<?> getAllProfiles();

    ResponseEntity<?> getProfileById(Integer id);

    ResponseEntity<?> getProfileByUserId(Integer userId);

    ResponseEntity<?> createProfile(Integer userId, ProfileRequestDTO request);

    ResponseEntity<?> updateProfile(Integer id, ProfileRequestDTO request);

    ResponseEntity<?> deleteProfile(Integer id);

    ResponseEntity<?> updateAvailability(Integer id, AvailabilityRequestDTO request);

    ResponseEntity<?> searchProfiles(Integer abilityId, String availability);

}
