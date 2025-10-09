package cn.poetize.blog.repository;

import cn.poetize.blog.domain.album.Album;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlbumRepository extends JpaRepository<Album, Long> {

    List<Album> findAllByVisibleTrueOrderByDisplayOrderAscCreateTimeDesc();
}
