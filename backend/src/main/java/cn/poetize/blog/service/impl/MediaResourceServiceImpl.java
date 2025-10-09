package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.storage.MediaResource;
import cn.poetize.blog.repository.MediaResourceRepository;
import cn.poetize.blog.service.MediaResourceService;
import cn.poetize.blog.service.dto.MediaResourceDTO;
import cn.poetize.blog.service.dto.PageResponse;
import org.dromara.x.file.storage.core.FileInfo;
import org.dromara.x.file.storage.core.FileStorageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 媒体资源业务实现，委托 x-file-storage 完成云存储操作。
 */
@Service
@Transactional
public class MediaResourceServiceImpl implements MediaResourceService {

    private static final int MAX_PAGE_SIZE = 50;

    private final FileStorageService fileStorageService;
    private final MediaResourceRepository mediaResourceRepository;

    public MediaResourceServiceImpl(FileStorageService fileStorageService,
                                    MediaResourceRepository mediaResourceRepository) {
        this.fileStorageService = fileStorageService;
        this.mediaResourceRepository = mediaResourceRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MediaResourceDTO upload(MultipartFile file, Long userId) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }
        FileInfo fileInfo = fileStorageService.of(file)
                .setOriginalFilename(file.getOriginalFilename())
                .upload();
        if (fileInfo == null || fileInfo.getUrl() == null) {
            throw new IllegalStateException("文件上传失败");
        }

        MediaResource mediaResource = new MediaResource();
        mediaResource.setOriginalName(fileInfo.getOriginalFilename());
        mediaResource.setStoredName(fileInfo.getFilename());
        mediaResource.setUrl(fileInfo.getUrl());
        mediaResource.setStoragePlatform(fileInfo.getPlatform());
        mediaResource.setContentType(fileInfo.getContentType());
        mediaResource.setSizeBytes(fileInfo.getSize());
        mediaResource.setCreatedBy(userId);
        mediaResource.setCreateTime(LocalDateTime.now());

        MediaResource saved = mediaResourceRepository.save(mediaResource);
        return toDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public PageResponse<MediaResourceDTO> list(int page, int size, String platform, String keyword) {
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        int safePage = Math.max(page, 1) - 1;
        PageRequest pageRequest = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "createTime"));
        String platformFilter = platform == null ? "" : platform;
        String keywordFilter = keyword == null ? "" : keyword;
        Page<MediaResource> resourcePage = mediaResourceRepository
                .findByStoragePlatformContainingIgnoreCaseAndOriginalNameContainingIgnoreCase(platformFilter, keywordFilter, pageRequest);
        List<MediaResourceDTO> records = resourcePage.getContent().stream()
                .map(this::toDto)
                .toList();
        return new PageResponse<>(resourcePage.getTotalElements(), safePage + 1, safeSize,
                resourcePage.getTotalPages(), records);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void delete(Long id) {
        MediaResource resource = mediaResourceRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("资源不存在"));
        fileStorageService.delete(resource.getUrl());
        mediaResourceRepository.delete(resource);
    }

    /** 将实体转换为 DTO。 */
    private MediaResourceDTO toDto(MediaResource resource) {
        return new MediaResourceDTO(
                resource.getId(),
                resource.getOriginalName(),
                resource.getStoredName(),
                resource.getUrl(),
                resource.getStoragePlatform(),
                resource.getContentType(),
                resource.getSizeBytes(),
                resource.getCreateTime()
        );
    }
}
