package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.site.FriendLink;
import cn.poetize.blog.domain.site.FriendLinkStatus;
import cn.poetize.blog.repository.FriendLinkRepository;
import cn.poetize.blog.service.FriendLinkAdminService;
import cn.poetize.blog.service.dto.FriendLinkAdminDTO;
import cn.poetize.blog.service.dto.FriendLinkSaveRequest;
import cn.poetize.blog.service.dto.FriendLinkStatusUpdateRequest;
import cn.poetize.blog.service.dto.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class FriendLinkAdminServiceImpl implements FriendLinkAdminService {

    private static final int MAX_PAGE_SIZE = 50;

    private final FriendLinkRepository friendLinkRepository;

    public FriendLinkAdminServiceImpl(FriendLinkRepository friendLinkRepository) {
        this.friendLinkRepository = friendLinkRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<FriendLinkAdminDTO> listFriendLinks(String status, int page, int size) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;
        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt"));

        Page<FriendLink> friendLinkPage;
        if (status != null && !status.isBlank()) {
            friendLinkPage = friendLinkRepository.findByStatus(parseStatus(status), pageRequest);
        } else {
            friendLinkPage = friendLinkRepository.findAll(pageRequest);
        }

        return new PageResponse<>(
                friendLinkPage.getTotalElements(),
                safePage + 1,
                safeSize,
                friendLinkPage.getTotalPages(),
                friendLinkPage.map(this::toAdminDTO).getContent()
        );
    }

    @Override
    @Transactional
    public FriendLinkAdminDTO createFriendLink(FriendLinkSaveRequest request) {
        FriendLink link = new FriendLink();
        applyFriendLink(link, request);
        link.setStatus(FriendLinkStatus.PENDING);
        LocalDateTime now = LocalDateTime.now();
        link.setCreatedAt(now);
        link.setUpdatedAt(now);
        FriendLink saved = friendLinkRepository.save(link);
        return toAdminDTO(saved);
    }

    @Override
    @Transactional
    public FriendLinkAdminDTO updateFriendLink(Long id, FriendLinkSaveRequest request) {
        FriendLink link = friendLinkRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Friend link not found"));
        applyFriendLink(link, request);
        link.setUpdatedAt(LocalDateTime.now());
        FriendLink saved = friendLinkRepository.save(link);
        return toAdminDTO(saved);
    }

    @Override
    @Transactional
    public FriendLinkAdminDTO updateFriendLinkStatus(Long id, FriendLinkStatusUpdateRequest request) {
        FriendLink link = friendLinkRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Friend link not found"));
        link.setStatus(parseStatus(request.status()));
        link.setUpdatedAt(LocalDateTime.now());
        FriendLink saved = friendLinkRepository.save(link);
        return toAdminDTO(saved);
    }

    @Override
    @Transactional
    public void deleteFriendLink(Long id) {
        if (!friendLinkRepository.existsById(id)) {
            throw new IllegalArgumentException("Friend link not found");
        }
        friendLinkRepository.deleteById(id);
    }

    private void applyFriendLink(FriendLink link, FriendLinkSaveRequest request) {
        link.setSiteName(request.siteName());
        link.setSiteUrl(request.siteUrl());
        link.setAvatarUrl(request.avatarUrl());
        link.setDescription(request.description());
        link.setPriority(request.priority());
        link.setCategory(request.category());
        link.setSubscribe(Boolean.TRUE.equals(request.subscribe()));
    }

    private FriendLinkStatus parseStatus(String status) {
        try {
            return FriendLinkStatus.valueOf(status.toUpperCase(Locale.ROOT));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid friend link status: " + status);
        }
    }

    private FriendLinkAdminDTO toAdminDTO(FriendLink link) {
        return new FriendLinkAdminDTO(
                link.getId(),
                link.getSiteName(),
                link.getSiteUrl(),
                link.getAvatarUrl(),
                link.getDescription(),
                link.getPriority(),
                link.getCategory(),
                link.isSubscribe(),
                link.getStatus(),
                link.getCreatedAt(),
                link.getUpdatedAt()
        );
    }
}
