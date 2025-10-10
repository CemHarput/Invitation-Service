package com.caseStudy.invitation_service.invitation_service.service;

import com.caseStudy.invitation_service.invitation_service.client.OrganizationClient;
import com.caseStudy.invitation_service.invitation_service.client.UserClient;
import com.caseStudy.invitation_service.invitation_service.dto.InvitationDTO;
import com.caseStudy.invitation_service.invitation_service.dto.PageResponse;
import com.caseStudy.invitation_service.invitation_service.enums.InviteStatus;
import com.caseStudy.invitation_service.invitation_service.exception.*;
import com.caseStudy.invitation_service.invitation_service.model.Invitation;
import com.caseStudy.invitation_service.invitation_service.repository.InvitationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static com.caseStudy.invitation_service.invitation_service.enums.InviteStatus.*;
import static java.time.temporal.ChronoUnit.DAYS;

@Service
@Transactional
public class InvitationService {

    private static final Logger log = LoggerFactory.getLogger(InvitationService.class);
    private final InvitationRepository invitationRepository;
    private final UserClient userClient;
    private final OrganizationClient orgClient;

    public InvitationService(InvitationRepository invitationRepository, UserClient userClient, OrganizationClient orgClient) {
        this.invitationRepository = invitationRepository;
        this.userClient = userClient;
        this.orgClient = orgClient;
    }


    private void ensureUserExists(UUID userId) {
        try {
            userClient.getUser(userId);
        } catch (feign.FeignException.NotFound nf) {
            throw new InvitationNotFoundException("Target user not found: " + userId);
        } catch (feign.FeignException e) {
            log.error("User Service is unavailable");
            throw new ServiceDownException("USER_SERVICE_UNAVAILABLE");
        }
    }

    private void ensureOrgExists(UUID orgId) {
        try {
            orgClient.getOrganizationById(orgId);
        } catch (feign.FeignException.NotFound nf) {
            throw new InvitationNotFoundException("Organization not found: " + orgId);
        } catch (feign.FeignException e) {
            log.error("Organization Service is unavailable");
            throw new ServiceDownException("ORG_SERVICE_UNAVAILABLE");
        }
    }


    public InvitationDTO invite(InvitationDTO req) {

        ensureUserExists(req.userId());
        ensureOrgExists(req.orgId());

        log.debug("Invite process has started, request details: {}",req);

        invitationRepository.findTopByOrganizationIdAndUserIdOrderByCreatedAtDesc(req.orgId(), req.userId())
                .ifPresent(last -> {
                    switch (last.getStatus()) {
                        case PENDING ->  throw new PendingInvitationExistsException();
                        case REJECTED -> throw new ReinviteNotAllowedException();
                        case ACCEPTED -> throw new InvitationInvalidStateException("User is already a member (last invitation accepted).");
                        default -> {}
                    }
                });

        Invitation inv = new Invitation();
        inv.setOrganizationId(req.orgId());
        inv.setUserId(req.userId());
        inv.setInvitationMessage(req.invitationMessage());
        inv.setStatus(PENDING);

        try {
            return InvitationDTO.convertFromInvitation(invitationRepository.save(inv));

        } catch (DataIntegrityViolationException ex) {
            log.error("Invite process failed completed, request details: {}",req);
            log.error("Error detail:",ex.fillInStackTrace());
            throw new PendingInvitationExistsException();
        }
    }
    public void accept(UUID invitationId,UUID userId) {
        log.debug("Invite's accept process started, invitation id: {}",invitationId);
        Invitation inv = invitationRepository.findById(invitationId)
                .orElseThrow(InvitationNotFoundException::new);

        if (inv.getStatus() == PENDING && inv.getCreatedAt().isBefore(Instant.now().minus(7, DAYS))) {
            inv.setStatus(EXPIRED);
            inv.setUpdatedAt(Instant.now());
            invitationRepository.save(inv);
            throw new InvitationExpiredException("Invitation expired!");
        }


        if (!inv.getUserId().equals(userId)) {
            throw new InvitationAccessDeniedException("Only the invited user can accept this invitation.");
        }

        if (inv.getStatus() != InviteStatus.PENDING) {
            throw new InvitationInvalidStateException("Only PENDING invitations can be accepted.");
        }

        inv.setStatus(InviteStatus.ACCEPTED);
        addMemberToOrganization(inv.getOrganizationId(),userId);
        invitationRepository.save(inv);
        log.debug("Invite's accept process successfully completed, invitation id: {}",invitationId);


    }
    private void addMemberToOrganization(UUID orgId, UUID userId) {
        try {
            ensureUserExists(userId);
            ensureOrgExists(orgId);
            orgClient.addMember(orgId, userId,userId);
            log.debug("Organization member add succeeded for org={}, user={}", orgId, userId);
        } catch (feign.FeignException e) {
            if (e.status() == 409) {
                log.warn("Member already exists in org={}, user={}. Treating as success.", orgId, userId);
                return;
            }
            log.error("Org-service addMember failed. org={}, user={}, status={}, body={}",
                    orgId, userId, e.status(), e.contentUTF8());
            throw new InvitationInvalidStateException("Organization membership could not be created.");
        }
    }
    public void reject(UUID invitationId) {
        log.debug("Reject's accept process started, invitation id: {}",invitationId);
        Invitation inv = invitationRepository.findById(invitationId)
                .orElseThrow(InvitationNotFoundException::new);

        if (inv.getStatus() != InviteStatus.PENDING) {
            throw new InvitationInvalidStateException("Only PENDING invitations can be rejected.");
        }

        inv.setStatus(InviteStatus.REJECTED);
        invitationRepository.save(inv);
        log.debug("Reject's accept process started, invitation id: {}",invitationId);
    }

    @Transactional(readOnly = true)
    public PageResponse<InvitationDTO> listByOrg(UUID orgId, Pageable p) {

        var page = invitationRepository.findAllByOrganizationId(orgId, p)
                .map(InvitationDTO::convertFromInvitation);

        return PageResponse.of(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );


    }
    @Transactional(readOnly = true)
    public PageResponse<InvitationDTO> listByOrgAndUser(UUID orgId,UUID userId, Pageable p) {
        var page = invitationRepository.findAllByOrganizationIdAndUserId(orgId, userId, p)
                .map(InvitationDTO::convertFromInvitation);
        return PageResponse.of(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public PageResponse<InvitationDTO> listByUser(UUID userId, Pageable p) {

        var page = invitationRepository.findAllByUserId(userId, p)
                .map(InvitationDTO::convertFromInvitation);

        return PageResponse.of(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }
    public int expireOldPending() {
        Instant threshold = Instant.now().minus(7, DAYS);
        return invitationRepository.bulkExpireOld(threshold);
    }

    @Transactional(readOnly = true)
    public InvitationDTO getByID(UUID id)  {
        log.debug("Fetching invitation by id: {}", id);
        Invitation u = invitationRepository.findById(id)
                .orElseThrow(() -> new InvitationNotFoundException("Invitation not found"));
        return InvitationDTO.convertFromInvitation(u);
    }

}
