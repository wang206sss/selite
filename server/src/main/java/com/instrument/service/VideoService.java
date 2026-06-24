package com.instrument.service;

import com.instrument.entity.Video;
import com.instrument.repository.VideoRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class VideoService {
    private final VideoRepository repo;
    public VideoService(VideoRepository repo) { this.repo = repo; }

    public List<Video> findAll() { return repo.findAllByOrderBySortOrderAscCreatedAtDesc(); }
    public List<Video> findFeatured() { return repo.findByFeaturedTrueOrderBySortOrderAsc(); }
    public Optional<Video> findById(Long id) { return repo.findById(id); }
    public Video save(Video v) { return repo.save(v); }
    public void delete(Long id) { repo.deleteById(id); }
}
