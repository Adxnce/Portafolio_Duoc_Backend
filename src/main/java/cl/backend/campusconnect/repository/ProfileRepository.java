package cl.backend.campusconnect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import cl.backend.campusconnect.model.ProfileEntity;

public interface ProfileRepository extends JpaRepository<ProfileEntity, Integer> {

    Optional<ProfileEntity> findByIdUser(Integer idUser);

    @Query(value = """
            SELECT
                p.id          AS profileId,
                p.id_user     AS userId,
                p.first_name  AS firstName,
                p.last_name   AS lastName,
                p.academic_description AS academicDescription,
                p.availability,
                p.portfolio_link AS portfolioLink,
                h.id          AS abilityId,
                h.name        AS abilityName,
                ap_all.level
            FROM profile p
            LEFT JOIN ability_profile ap_all ON ap_all.profile_id = p.id
            LEFT JOIN hability h ON h.id = ap_all.ability_id
            WHERE p.id IN (
                SELECT DISTINCT p2.id
                FROM profile p2
                LEFT JOIN ability_profile ap ON ap.profile_id = p2.id
                WHERE (:abilityId IS NULL OR ap.ability_id = :abilityId)
                AND   (:availability IS NULL OR p2.availability::text LIKE '%' || :availability || '%')
            )
            ORDER BY p.id
            """, nativeQuery = true)
    List<ProfileAbilityFlat> searchProfiles(
            @Param("abilityId") Integer abilityId,
            @Param("availability") String availability);

}
