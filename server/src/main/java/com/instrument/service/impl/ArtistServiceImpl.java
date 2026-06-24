package com.instrument.service.impl;

import com.instrument.entity.Artist;
import com.instrument.repository.ArtistRepository;
import com.instrument.service.ArtistService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ArtistServiceImpl implements ArtistService {

    private final ArtistRepository artistRepository;

    public ArtistServiceImpl(ArtistRepository artistRepository) {
        this.artistRepository = artistRepository;
    }

    @Override
    public Page<Artist> searchArtists(String keyword, Pageable pageable) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return artistRepository.findByNameContainingIgnoreCase(keyword.trim(), pageable);
        }
        return artistRepository.findAll(pageable);
    }

    @Override
    public Artist findById(Long id) {
        return artistRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("艺术家不存在: " + id));
    }

    @Override
    @Transactional
    public Artist save(Artist artist) {
        return artistRepository.save(artist);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        artistRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void updateVisibility(Long id, boolean visible) {
        Artist artist = findById(id);
        artist.setVisible(visible);
        artistRepository.save(artist);
    }

    @Override
    @Transactional
    public void updateFeatured(Long id, boolean featured) {
        Artist artist = findById(id);
        artist.setFeatured(featured);
        artistRepository.save(artist);
    }

    @Override
    public List<Artist> getFeaturedArtists(int limit) {
        int fetchLimit = Math.max(limit, 1);
        List<Artist> featured = artistRepository.findTop6ByFeaturedTrueAndVisibleTrueOrderBySortOrderAscUpdatedAtDesc();
        if (featured.size() > fetchLimit) {
            return featured.subList(0, fetchLimit);
        }
        return featured;
    }

    @Override
    public List<Artist> getVisibleArtists() {
        return artistRepository.findAllByVisibleTrueOrderBySortOrderAscNameAsc();
    }

    @Override
    @Transactional
    public void deleteByIds(List<Long> ids) {
        for (Long id : ids) {
            deleteById(id);
        }
    }

    @Override
    @Transactional
    public void updateVisibilityByIds(List<Long> ids, boolean visible) {
        for (Long id : ids) {
            updateVisibility(id, visible);
        }
    }
}

