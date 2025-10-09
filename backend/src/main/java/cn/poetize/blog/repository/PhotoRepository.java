package cn.poetize.blog.repository;

import cn.poetize.blog.domain.album.Photo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PhotoRepository extends JpaRepository<Photo, Long> {

    List<Photo> findByAlbumIdOrderByTakenAtDescCreateTimeDesc(Long albumId);

    long countByAlbumId(Long albumId);
}
