package com.instrument.repository;

import com.instrument.entity.TranslationCache;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TranslationCacheRepository extends JpaRepository<TranslationCache, Long> {
    Optional<TranslationCache> findBySourceHashAndTargetLang(String sourceHash, String targetLang);
}
