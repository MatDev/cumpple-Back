package com.cumpple.user.repository;

import com.cumpple.user.entity.Couple;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CoupleRepository extends JpaRepository<Couple, UUID> {

    @Query("SELECT c FROM Couple c WHERE c.memberOneId = :userId OR c.memberTwoId = :userId")
    Optional<Couple> findByMember(UUID userId);

    boolean existsByMemberOneIdAndStatusNot(UUID memberOneId, Couple.CoupleStatus status);
    boolean existsByMemberTwoIdAndStatusNot(UUID memberTwoId, Couple.CoupleStatus status);
}
