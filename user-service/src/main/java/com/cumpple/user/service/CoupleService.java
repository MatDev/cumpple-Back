package com.cumpple.user.service;

import com.cumpple.user.dto.CoupleResponse;
import com.cumpple.user.dto.InviteLinkResponse;
import com.cumpple.user.entity.Couple;
import com.cumpple.user.entity.InviteLink;
import com.cumpple.user.entity.UserProfile;
import com.cumpple.user.exception.CoupleException;
import com.cumpple.user.repository.CoupleRepository;
import com.cumpple.user.repository.InviteLinkRepository;
import com.cumpple.user.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CoupleService {

    private final CoupleRepository coupleRepository;
    private final InviteLinkRepository inviteLinkRepository;
    private final UserProfileRepository userProfileRepository;

    @Value("${invite.link.base-url}")
    private String inviteBaseUrl;

    @Value("${invite.link.expiration-hours}")
    private int expirationHours;

    /**
     * El usuario crea una pareja (queda en estado PENDING hasta que otro acepte el invite).
     */
    @Transactional
    public InviteLinkResponse createCoupleAndGenerateInvite(UUID creatorId) {
        if (coupleRepository.findByMember(creatorId).isPresent()) {
            throw new CoupleException("Ya perteneces a una pareja activa");
        }

        Couple couple = Couple.builder()
                .memberOneId(creatorId)
                .status(Couple.CoupleStatus.PENDING)
                .build();
        couple = coupleRepository.save(couple);

        // Vincular perfil del creador a la pareja
        UserProfile profile = userProfileRepository.findById(creatorId)
                .orElseThrow(() -> new CoupleException("Perfil no encontrado"));
        profile.setCouple(couple);
        userProfileRepository.save(profile);

        return generateInvite(creatorId, couple.getId());
    }

    /**
     * Genera un nuevo link de invitación para la pareja existente.
     */
    @Transactional
    public InviteLinkResponse generateInvite(UUID userId, UUID coupleId) {
        String token = UUID.randomUUID().toString().replace("-", "");
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(expirationHours);

        InviteLink invite = InviteLink.builder()
                .token(token)
                .createdByUserId(userId)
                .coupleId(coupleId)
                .expiresAt(expiresAt)
                .used(false)
                .build();
        inviteLinkRepository.save(invite);

        return InviteLinkResponse.builder()
                .inviteUrl(inviteBaseUrl + "/" + token)
                .token(token)
                .expiresAt(expiresAt)
                .build();
    }

    /**
     * El segundo usuario acepta el invite y se une a la pareja.
     */
    @Transactional
    public CoupleResponse acceptInvite(UUID joiningUserId, String token) {
        InviteLink invite = inviteLinkRepository.findByTokenAndUsedFalse(token)
                .orElseThrow(() -> new CoupleException("Invitación inválida o expirada"));

        if (invite.getExpiresAt().isBefore(LocalDateTime.now())) {
            throw new CoupleException("El link de invitación ha expirado");
        }

        if (invite.getCreatedByUserId().equals(joiningUserId)) {
            throw new CoupleException("No puedes unirte a tu propia invitación");
        }

        if (coupleRepository.findByMember(joiningUserId).isPresent()) {
            throw new CoupleException("Ya perteneces a una pareja");
        }

        Couple couple = coupleRepository.findById(invite.getCoupleId())
                .orElseThrow(() -> new CoupleException("Pareja no encontrada"));

        if (couple.getStatus() != Couple.CoupleStatus.PENDING) {
            throw new CoupleException("Esta invitación ya no está disponible");
        }

        couple.setMemberTwoId(joiningUserId);
        couple.setStatus(Couple.CoupleStatus.ACTIVE);
        coupleRepository.save(couple);

        invite.setUsed(true);
        inviteLinkRepository.save(invite);

        // Vincular perfil del segundo miembro
        UserProfile profile = userProfileRepository.findById(joiningUserId)
                .orElseThrow(() -> new CoupleException("Perfil no encontrado"));
        profile.setCouple(couple);
        userProfileRepository.save(profile);

        log.info("Pareja {} activada. Miembros: {} y {}", couple.getId(), couple.getMemberOneId(), couple.getMemberTwoId());

        return toResponse(couple);
    }

    /**
     * Un usuario sale de la pareja (la disuelve).
     */
    @Transactional
    public void leaveCouple(UUID userId) {
        Couple couple = coupleRepository.findByMember(userId)
                .orElseThrow(() -> new CoupleException("No perteneces a ninguna pareja"));

        couple.setStatus(Couple.CoupleStatus.DISSOLVED);
        coupleRepository.save(couple);

        // Desvincular perfiles
        userProfileRepository.findById(couple.getMemberOneId()).ifPresent(p -> { p.setCouple(null); userProfileRepository.save(p); });
        if (couple.getMemberTwoId() != null) {
            userProfileRepository.findById(couple.getMemberTwoId()).ifPresent(p -> { p.setCouple(null); userProfileRepository.save(p); });
        }

        log.info("Pareja {} disuelta por usuario {}", couple.getId(), userId);
    }

    public CoupleResponse getMyCouple(UUID userId) {
        return coupleRepository.findByMember(userId)
                .map(this::toResponse)
                .orElseThrow(() -> new CoupleException("No perteneces a ninguna pareja"));
    }

    private CoupleResponse toResponse(Couple c) {
        return CoupleResponse.builder()
                .id(c.getId())
                .memberOneId(c.getMemberOneId())
                .memberTwoId(c.getMemberTwoId())
                .status(c.getStatus().name())
                .build();
    }
}
