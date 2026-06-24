package com.instrument.repository;

import com.instrument.entity.TranslationConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TranslationConfigRepository extends JpaRepository<TranslationConfig, Long> {

    /** 获取启用的配置（通常只有一条记录） */
    Optional<TranslationConfig> findFirstByEnabledTrue();
}
