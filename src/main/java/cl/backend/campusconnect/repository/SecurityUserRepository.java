package cl.backend.campusconnect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import cl.backend.campusconnect.model.SecurityUser;

public interface SecurityUserRepository extends JpaRepository<SecurityUser, Integer> {

    Optional<SecurityUser> findByUserEmail(String userEmail);

    @Transactional
    void deleteByUserEmail(String userEmail);

}
