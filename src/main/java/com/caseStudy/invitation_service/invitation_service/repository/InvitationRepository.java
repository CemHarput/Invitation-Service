package com.caseStudy.invitation_service.invitation_service.repository;

import com.caseStudy.invitation_service.invitation_service.enums.InviteStatus;
import com.caseStudy.invitation_service.invitation_service.model.Invitation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
    Optional<Invitation> findTopByOrganizationIdAndUserIdOrderByCreatedAtDesc(UUID orgId, UUID userId);

    Page<Invitation> findAllByOrganizationId(UUID orgId, Pageable p);
    Page<Invitation> findAllByUserId(UUID userId, Pageable p);
    Page<Invitation> findAllByOrganizationIdAndUserId(UUID orgId,UUID userId, Pageable p);
    @Modifying
    @Query("""
    UPDATE Invitation i
       SET i.status = com.caseStudy.invitation_service.invitation_service.enums.InviteStatus.EXPIRED,
           i.updatedAt = CURRENT_TIMESTAMP
     WHERE i.status = com.caseStudy.invitation_service.invitation_service.enums.InviteStatus.PENDING
       AND i.createdAt < :threshold
  """)
    int bulkExpireOld(Instant threshold);
}
