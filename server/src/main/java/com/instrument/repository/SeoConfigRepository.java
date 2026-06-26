package com.instrument.repository;

import com.instrument.entity.SeoConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SeoConfigRepository extends JpaRepository<SeoConfig, Long> {
    Optional<SeoConfig> findByPagePath(String pagePath);
}