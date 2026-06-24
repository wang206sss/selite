package com.instrument.repository;

import com.instrument.entity.SocialLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SocialLinkRepository extends JpaRepository<SocialLink, Long> {
    List<SocialLink> findAllByOrderBySortOrderAsc();
    List<SocialLink> findByVisibleTrueOrderBySortOrderAsc();
}
