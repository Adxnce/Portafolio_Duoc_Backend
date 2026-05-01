package cl.backend.campusconnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.campusconnect.model.AbilityProfileEntity;

public interface AbilityProfileRepository extends JpaRepository<AbilityProfileEntity, Integer> {

    List<AbilityProfileEntity> findByProfileId(Integer profileId);

    Optional<AbilityProfileEntity> findByProfileIdAndAbilityId(Integer profileId, Integer abilityId);

    boolean existsByProfileIdAndAbilityId(Integer profileId, Integer abilityId);

    @Transactional
    void deleteByProfileIdAndAbilityId(Integer profileId, Integer abilityId);

}
