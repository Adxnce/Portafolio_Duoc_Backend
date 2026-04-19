package cl.backend.campusconnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import cl.backend.campusconnect.model.ProfileEntity;

public interface ProfileRepository extends JpaRepository<ProfileEntity, Integer> {

    Optional<ProfileEntity> findByIdUser(Integer idUser);

}
