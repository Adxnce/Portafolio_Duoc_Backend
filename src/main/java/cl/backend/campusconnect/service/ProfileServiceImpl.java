package cl.backend.campusconnect.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import cl.backend.campusconnect.dto.AbilityProfileResponseDTO;
import cl.backend.campusconnect.dto.AvailabilityRequestDTO;
import cl.backend.campusconnect.dto.ProfileRequestDTO;
import cl.backend.campusconnect.dto.ProfileResponseDTO;
import cl.backend.campusconnect.dto.ProfileSearchResponseDTO;
import cl.backend.campusconnect.model.ProfileEntity;
import cl.backend.campusconnect.repository.ProfileAbilityFlat;
import cl.backend.campusconnect.repository.ProfileRepository;
import cl.backend.campusconnect.repository.UserRepository;

@Service
public class ProfileServiceImpl implements ProfileService {

    @Autowired
    private ProfileRepository profileRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    public ResponseEntity<?> getAllProfiles() {
        List<ProfileResponseDTO> profiles = profileRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(profiles);
    }

    @Override
    public ResponseEntity<?> getProfileById(Integer id) {
        Optional<ProfileEntity> profileOpt = profileRepository.findById(id);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }
        return ResponseEntity.ok(toResponseDTO(profileOpt.get()));
    }

    @Override
    public ResponseEntity<?> getProfileByUserId(Integer userId) {
        Optional<ProfileEntity> profileOpt = profileRepository.findByIdUser(userId);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado para el usuario indicado"));
        }
        return ResponseEntity.ok(toResponseDTO(profileOpt.get()));
    }

    @Override
    public ResponseEntity<?> createProfile(Integer userId, ProfileRequestDTO request) {
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Usuario no encontrado"));
        }

        if (profileRepository.findByIdUser(userId).isPresent()) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "El usuario ya tiene un perfil"));
        }

        ProfileEntity profile = ProfileEntity.builder()
                .idUser(userId)
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .academicDescription(request.getAcademicDescription())
                .availability(request.getAvailability())
                .portfolioLink(request.getPortfolioLink())
                .build();

        profileRepository.save(profile);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseDTO(profile));
    }

    @Override
    public ResponseEntity<?> updateProfile(Integer id, ProfileRequestDTO request) {
        Optional<ProfileEntity> profileOpt = profileRepository.findById(id);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }

        ProfileEntity profile = profileOpt.get();

        if (request.getFirstName() != null) {
            profile.setFirstName(request.getFirstName());
        }
        if (request.getLastName() != null) {
            profile.setLastName(request.getLastName());
        }
        if (request.getAcademicDescription() != null) {
            profile.setAcademicDescription(request.getAcademicDescription());
        }
        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }
        if (request.getPortfolioLink() != null) {
            profile.setPortfolioLink(request.getPortfolioLink());
        }

        profileRepository.save(profile);
        return ResponseEntity.ok(toResponseDTO(profile));
    }

    @Override
    public ResponseEntity<?> deleteProfile(Integer id) {
        if (!profileRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }
        profileRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Perfil eliminado correctamente"));
    }

    @Override
    public ResponseEntity<?> updateAvailability(Integer id, AvailabilityRequestDTO request) {
        Optional<ProfileEntity> profileOpt = profileRepository.findById(id);
        if (profileOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Perfil no encontrado"));
        }

        if (request.getAvailability() == null || request.getAvailability().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "El campo availability es obligatorio"));
        }

        ProfileEntity profile = profileOpt.get();
        profile.setAvailability(request.getAvailability());
        profileRepository.save(profile);
        return ResponseEntity.ok(toResponseDTO(profile));
    }

    @Override
    public ResponseEntity<?> searchProfiles(Integer abilityId, String availability) {
        if (abilityId == null && (availability == null || availability.isBlank())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("message", "Debe proporcionar al menos un criterio de búsqueda: abilityId o availability"));
        }

        String availabilityParam = (availability == null || availability.isBlank()) ? null : availability;

        List<ProfileAbilityFlat> flatResults = profileRepository.searchProfiles(abilityId, availabilityParam);

        Map<Integer, ProfileSearchResponseDTO> grouped = new LinkedHashMap<>();
        for (ProfileAbilityFlat row : flatResults) {
            grouped.computeIfAbsent(row.getProfileId(), pid -> ProfileSearchResponseDTO.builder()
                    .id(row.getProfileId())
                    .userId(row.getUserId())
                    .firstName(row.getFirstName())
                    .lastName(row.getLastName())
                    .academicDescription(row.getAcademicDescription())
                    .availability(row.getAvailability())
                    .portfolioLink(row.getPortfolioLink())
                    .abilities(new ArrayList<>())
                    .build());

            if (row.getAbilityId() != null) {
                grouped.get(row.getProfileId()).getAbilities().add(
                        AbilityProfileResponseDTO.builder()
                                .abilityId(row.getAbilityId())
                                .abilityName(row.getAbilityName())
                                .level(row.getLevel())
                                .build());
            }
        }

        return ResponseEntity.ok(new ArrayList<>(grouped.values()));
    }

    private ProfileResponseDTO toResponseDTO(ProfileEntity profile) {
        return ProfileResponseDTO.builder()
                .id(profile.getId())
                .userId(profile.getIdUser())
                .firstName(profile.getFirstName())
                .lastName(profile.getLastName())
                .academicDescription(profile.getAcademicDescription())
                .availability(profile.getAvailability())
                .portfolioLink(profile.getPortfolioLink())
                .build();
    }

}
