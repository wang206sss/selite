package com.instrument.service;

import com.instrument.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface ArtistService {

    Page<Artist> searchArtists(String keyword, Pageable pageable);

    Artist findById(Long id);

    Artist save(Artist artist);

    void deleteById(Long id);

    void updateVisibility(Long id, boolean visible);

    void updateFeatured(Long id, boolean featured);

    List<Artist> getFeaturedArtists(int limit);

    List<Artist> getVisibleArtists();
    
    /**
     * 批量删除艺术家
     * @param ids 艺术家ID列表
     */
    void deleteByIds(List<Long> ids);
    
    /**
     * 批量更新艺术家可见性
     * @param ids 艺术家ID列表
     * @param visible 是否可见
     */
    void updateVisibilityByIds(List<Long> ids, boolean visible);
}

