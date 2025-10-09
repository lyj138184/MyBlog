package cn.poetize.blog.service.impl;

import cn.poetize.blog.domain.album.Album;
import cn.poetize.blog.domain.album.Photo;
import cn.poetize.blog.repository.AlbumRepository;
import cn.poetize.blog.repository.PhotoRepository;
import cn.poetize.blog.service.AlbumService;
import cn.poetize.blog.service.dto.AlbumDTO;
import cn.poetize.blog.service.dto.AlbumSaveRequest;
import cn.poetize.blog.service.dto.PhotoDTO;
import cn.poetize.blog.service.dto.PhotoSaveRequest;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 相册业务实现，处理相册与照片的管理逻辑。
 */
@Service
@Transactional
public class AlbumServiceImpl implements AlbumService {

    private final AlbumRepository albumRepository;
    private final PhotoRepository photoRepository;

    public AlbumServiceImpl(AlbumRepository albumRepository, PhotoRepository photoRepository) {
        this.albumRepository = albumRepository;
        this.photoRepository = photoRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<AlbumDTO> listAlbums(String category, boolean includeHidden) {
        List<Album> albums;
        if (includeHidden) {
            albums = albumRepository.findAll(defaultSort());
        } else {
            albums = albumRepository.findAllByVisibleTrueOrderByDisplayOrderAscCreateTimeDesc();
        }
        return albums.stream()
                .filter(album -> filterByCategory(album, category))
                .map(this::toAlbumDto)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public AlbumDTO getAlbum(Long id) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Album not found"));
        return toAlbumDto(album);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AlbumDTO createAlbum(AlbumSaveRequest request) {
        Album album = new Album();
        applyAlbumRequest(album, request);
        LocalDateTime now = LocalDateTime.now();
        album.setCreateTime(now);
        album.setUpdateTime(now);
        Album saved = albumRepository.save(album);
        return toAlbumDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public AlbumDTO updateAlbum(Long id, AlbumSaveRequest request) {
        Album album = albumRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Album not found"));
        applyAlbumRequest(album, request);
        album.setUpdateTime(LocalDateTime.now());
        Album saved = albumRepository.save(album);
        return toAlbumDto(saved);
    }

    /** 删除相册 */
    @Override
    public void deleteAlbum(Long id) {
        albumRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public List<PhotoDTO> listPhotos(Long albumId) {
        ensureAlbumExists(albumId);
        return photoRepository.findByAlbumIdOrderByTakenAtDescCreateTimeDesc(albumId)
                .stream()
                .map(this::toPhotoDto)
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PhotoDTO createPhoto(PhotoSaveRequest request) {
        ensureAlbumExists(request.albumId());
        Photo photo = new Photo();
        applyPhotoRequest(photo, request);
        LocalDateTime now = LocalDateTime.now();
        photo.setCreateTime(now);
        photo.setUpdateTime(now);
        Photo saved = photoRepository.save(photo);
        return toPhotoDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PhotoDTO updatePhoto(Long id, PhotoSaveRequest request) {
        Photo photo = photoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Photo not found"));
        ensureAlbumExists(request.albumId());
        applyPhotoRequest(photo, request);
        photo.setUpdateTime(LocalDateTime.now());
        Photo saved = photoRepository.save(photo);
        return toPhotoDto(saved);
    }

    /** 删除照片 */
    @Override
    public void deletePhoto(Long id) {
        photoRepository.deleteById(id);
    }

    private void ensureAlbumExists(Long albumId) {
        if (!albumRepository.existsById(albumId)) {
            throw new EntityNotFoundException("Album not found");
        }
    }

    private void applyAlbumRequest(Album album, AlbumSaveRequest request) {
        album.setTitle(request.title());
        album.setDescription(request.description());
        album.setCoverImage(request.coverImage());
        album.setCategory(request.category());
        album.setDisplayOrder(request.displayOrder() == null ? 0 : request.displayOrder());
        album.setVisible(request.visible() == null || request.visible());
    }

    private void applyPhotoRequest(Photo photo, PhotoSaveRequest request) {
        photo.setAlbumId(request.albumId());
        photo.setUrl(request.url());
        photo.setTitle(request.title());
        photo.setDescription(request.description());
        photo.setTakenAt(request.takenAt());
    }

    private boolean filterByCategory(Album album, String category) {
        if (category == null || category.isBlank()) {
            return true;
        }
        String albumCategory = album.getCategory();
        return albumCategory != null && albumCategory.equalsIgnoreCase(category);
    }

    private AlbumDTO toAlbumDto(Album album) {
        long photoCount = photoRepository.countByAlbumId(album.getId());
        return new AlbumDTO(
                album.getId(),
                album.getTitle(),
                album.getDescription(),
                album.getCoverImage(),
                album.getCategory(),
                album.getDisplayOrder() == null ? 0 : album.getDisplayOrder(),
                album.getVisible() == null || album.getVisible(),
                photoCount,
                album.getCreateTime()
        );
    }

    private PhotoDTO toPhotoDto(Photo photo) {
        return new PhotoDTO(
                photo.getId(),
                photo.getAlbumId(),
                photo.getUrl(),
                photo.getTitle(),
                photo.getDescription(),
                photo.getTakenAt(),
                photo.getCreateTime()
        );
    }

    private Sort defaultSort() {
        return Sort.by(Sort.Direction.ASC, "displayOrder")
                .and(Sort.by(Sort.Direction.DESC, "createTime"));
    }
}
