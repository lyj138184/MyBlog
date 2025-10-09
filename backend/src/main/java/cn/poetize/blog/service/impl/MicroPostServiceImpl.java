package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.micro.MicroPost;
import cn.poetize.blog.domain.user.User;
import cn.poetize.blog.repository.MicroPostRepository;
import cn.poetize.blog.repository.UserRepository;
import cn.poetize.blog.service.MicroPostService;
import cn.poetize.blog.service.dto.AuthorDTO;
import cn.poetize.blog.service.dto.CreateMicroPostRequest;
import cn.poetize.blog.service.dto.MicroPostDTO;
import cn.poetize.blog.service.dto.PageResponse;
import cn.poetize.blog.service.dto.UpdateMicroPostRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 随笔业务实现，封装随笔的 CRUD 逻辑与数据转换。
 */
@Service
@Transactional
public class MicroPostServiceImpl implements MicroPostService {

    private final MicroPostRepository microPostRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public MicroPostServiceImpl(MicroPostRepository microPostRepository,
                                UserRepository userRepository,
                                ObjectMapper objectMapper) {
        this.microPostRepository = microPostRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<MicroPostDTO> listMicroPosts(int page, int size, boolean includeHidden) {
        Pageable pageable = buildPageable(page, size);
        Page<MicroPost> result = includeHidden
                ? microPostRepository.findAll(pageable)
                : microPostRepository.findAllByVisibleTrueOrderByCreateTimeDesc(pageable);
        Map<Long, User> userMap = loadUsers(result.getContent());
        List<MicroPostDTO> records = result.getContent().stream()
                .map(post -> toDto(post, userMap))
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
    public MicroPostDTO getMicroPost(Long id) {
        MicroPost post = microPostRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Micro post not found"));
        User user = userRepository.findById(post.getUserId()).orElse(null);
        return toDto(post, user == null ? Collections.emptyMap() : Map.of(user.getId(), user));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MicroPostDTO createMicroPost(Long userId, CreateMicroPostRequest request) {
        MicroPost entity = new MicroPost();
        entity.setUserId(userId);
        entity.setContent(request.content());
        entity.setImages(writeImages(request.images()));
        entity.setLikeCount(0L);
        entity.setCommentCount(0L);
        entity.setShareCount(0L);
        entity.setPinned(Boolean.TRUE.equals(request.pinned()));
        entity.setVisible(request.visible() == null || request.visible());
        LocalDateTime now = LocalDateTime.now();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        MicroPost saved = microPostRepository.save(entity);
        User user = userRepository.findById(userId).orElse(null);
        return toDto(saved, user == null ? Collections.emptyMap() : Map.of(user.getId(), user));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MicroPostDTO updateMicroPost(Long id, UpdateMicroPostRequest request) {
        MicroPost entity = microPostRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Micro post not found"));
        entity.setContent(request.content());
        entity.setImages(writeImages(request.images()));
        if (request.pinned() != null) {
            entity.setPinned(request.pinned());
        }
        if (request.visible() != null) {
            entity.setVisible(request.visible());
        }
        entity.setUpdateTime(LocalDateTime.now());
        MicroPost saved = microPostRepository.save(entity);
        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toDto(saved, user == null ? Collections.emptyMap() : Map.of(user.getId(), user));
    }

    /** 删除随笔 */
    @Override
    public void deleteMicroPost(Long id) {
        microPostRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void toggleVisibility(Long id, boolean visible) {
        MicroPost entity = microPostRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Micro post not found"));
        entity.setVisible(visible);
        entity.setUpdateTime(LocalDateTime.now());
        microPostRepository.save(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MicroPostDTO incrementLike(Long id) {
        MicroPost entity = microPostRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Micro post not found"));
        long likeCount = entity.getLikeCount() == null ? 0L : entity.getLikeCount();
        entity.setLikeCount(likeCount + 1);
        entity.setUpdateTime(LocalDateTime.now());
        MicroPost saved = microPostRepository.save(entity);
        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toDto(saved, user == null ? Collections.emptyMap() : Map.of(saved.getUserId(), user));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MicroPostDTO incrementShare(Long id) {
        MicroPost entity = microPostRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Micro post not found"));
        long shareCount = entity.getShareCount() == null ? 0L : entity.getShareCount();
        entity.setShareCount(shareCount + 1);
        entity.setUpdateTime(LocalDateTime.now());
        MicroPost saved = microPostRepository.save(entity);
        User user = userRepository.findById(saved.getUserId()).orElse(null);
        return toDto(saved, user == null ? Collections.emptyMap() : Map.of(saved.getUserId(), user));
    }

    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page - 1, 0);
        int safeSize = Math.min(Math.max(size, 1), 20);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createTime"));
    }

    private Map<Long, User> loadUsers(List<MicroPost> posts) {
        Set<Long> userIds = posts.stream()
                .map(MicroPost::getUserId)
                .collect(Collectors.toSet());
        if (userIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return userRepository.findAllById(userIds).stream()
                .collect(Collectors.toMap(User::getId, user -> user));
    }

    private MicroPostDTO toDto(MicroPost post, Map<Long, User> userMap) {
        User user = userMap.get(post.getUserId());
        AuthorDTO author = toAuthor(post.getUserId(), user);
        return new MicroPostDTO(
                post.getId(),
                author,
                post.getContent(),
                readImages(post.getImages()),
                post.getLikeCount() == null ? 0L : post.getLikeCount(),
                post.getCommentCount() == null ? 0L : post.getCommentCount(),
                post.getShareCount() == null ? 0L : post.getShareCount(),
                Boolean.TRUE.equals(post.getPinned()),
                post.getVisible() == null || post.getVisible(),
                post.getCreateTime()
        );
    }

    private AuthorDTO toAuthor(Long userId, User user) {
        if (user == null) {
            return new AuthorDTO(userId, "访客", null);
        }
        String nickname = user.getNickname() == null || user.getNickname().isBlank()
                ? user.getUsername()
                : user.getNickname();
        return new AuthorDTO(user.getId(), nickname, user.getAvatar());
    }

    private List<String> readImages(String payload) {
        if (payload == null || payload.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(payload, objectMapper.getTypeFactory().constructCollectionType(List.class, String.class));
        } catch (JsonProcessingException ex) {
            return List.of();
        }
    }

    private String writeImages(List<String> images) {
        if (images == null || images.isEmpty()) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(images);
        } catch (JsonProcessingException ex) {
            throw new IllegalArgumentException("Invalid image payload");
        }
    }
}
