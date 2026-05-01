package cl.backend.campusconnect.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.backend.campusconnect.model.AbilityEntity;

public interface HabilityRepository extends JpaRepository<AbilityEntity, Integer> {

    boolean existsByName(String name);

}
