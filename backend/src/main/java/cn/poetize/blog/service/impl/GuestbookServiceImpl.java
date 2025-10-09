package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.guestbook.GuestbookMessage;
import cn.poetize.blog.repository.GuestbookMessageRepository;
import cn.poetize.blog.service.GuestbookService;
import cn.poetize.blog.service.dto.CreateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.GuestbookMessageDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateGuestbookMessageRequest;
import cn.poetize.blog.service.dto.UpdateGuestbookStatusRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 留言墙业务实现，封装留言的新增、审核与查询逻辑。
 */
@Service
@Transactional
public class GuestbookServiceImpl implements GuestbookService {

    private static final String DEFAULT_STATUS = "PUBLISHED";

    private final GuestbookMessageRepository guestbookMessageRepository;

    public GuestbookServiceImpl(GuestbookMessageRepository guestbookMessageRepository) {
        this.guestbookMessageRepository = guestbookMessageRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<GuestbookMessageDTO> listMessages(int page, int size, String status) {
        Pageable pageable = buildPageable(page, size);
        Page<GuestbookMessage> result;
        if (status == null || status.isBlank()) {
            result = guestbookMessageRepository.findByStatusOrderByCreateTimeDesc(DEFAULT_STATUS, pageable);
        } else if ("ALL".equalsIgnoreCase(status)) {
            result = guestbookMessageRepository.findAllByOrderByCreateTimeDesc(pageable);
        } else {
            result = guestbookMessageRepository.findByStatusOrderByCreateTimeDesc(status, pageable);
        }
        List<GuestbookMessageDTO> records = result.getContent().stream()
                .map(this::toDto)
                .toList();
        return new PageResponse<>(
                result.getTotalElements(),
                result.getNumber() + 1,
                result.getSize(),
                result.getTotalPages(),
                records
        );
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public GuestbookMessageDTO getMessage(Long id) {
        GuestbookMessage entity = guestbookMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Guestbook message not found"));
        return toDto(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GuestbookMessageDTO createMessage(Long userId, CreateGuestbookMessageRequest request, String ipAddress) {
        GuestbookMessage message = new GuestbookMessage();
        message.setUserId(userId);
        applyCreateRequest(message, request);
        message.setIpAddress(ipAddress);
        message.setStatus(DEFAULT_STATUS);
        LocalDateTime now = LocalDateTime.now();
        message.setCreateTime(now);
        message.setUpdateTime(now);
        GuestbookMessage saved = guestbookMessageRepository.save(message);
        return toDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GuestbookMessageDTO updateMessage(Long id, UpdateGuestbookMessageRequest request) {
        GuestbookMessage entity = guestbookMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Guestbook message not found"));
        entity.setNickname(request.nickname());
        entity.setEmail(request.email());
        entity.setWebsite(request.website());
        entity.setContent(request.content());
        entity.setBubbleColor(request.bubbleColor());
        entity.setUpdateTime(LocalDateTime.now());
        GuestbookMessage saved = guestbookMessageRepository.save(entity);
        return toDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GuestbookMessageDTO updateStatus(Long id, UpdateGuestbookStatusRequest request) {
        GuestbookMessage entity = guestbookMessageRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Guestbook message not found"));
        entity.setStatus(request.status());
        entity.setUpdateTime(LocalDateTime.now());
        GuestbookMessage saved = guestbookMessageRepository.save(entity);
        return toDto(saved);
    }

    /** 删除留言 */
    @Override
    public void deleteMessage(Long id) {
        guestbookMessageRepository.deleteById(id);
    }

    private void applyCreateRequest(GuestbookMessage message, CreateGuestbookMessageRequest request) {
        message.setNickname(request.nickname());
        message.setEmail(request.email());
        message.setWebsite(request.website());
        message.setContent(request.content());
        message.setBubbleColor(request.bubbleColor());
    }

    private GuestbookMessageDTO toDto(GuestbookMessage entity) {
        return new GuestbookMessageDTO(
                entity.getId(),
                entity.getUserId(),
                entity.getNickname(),
                entity.getEmail(),
                entity.getWebsite(),
                entity.getContent(),
                entity.getBubbleColor(),
                entity.getStatus(),
                entity.getCreateTime()
        );
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page - 1, 0);
        int safeSize = Math.min(Math.max(size, 1), 20);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createTime"));
    }
}
