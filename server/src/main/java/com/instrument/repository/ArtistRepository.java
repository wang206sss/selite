package com.instrument.repository;

import com.instrument.entity.Artist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    Page<Artist> findByNameContainingIgnoreCase(String keyword, Pageable pageable);

    List<Artist> findTop6ByFeaturedTrueAndVisibleTrueOrderBySortOrderAscUpdatedAtDesc();

    List<Artist> findAllByVisibleTrueOrderBySortOrderAscNameAsc();
}

