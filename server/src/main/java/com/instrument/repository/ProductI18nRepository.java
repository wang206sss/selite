package com.instrument.repository;

import com.instrument.entity.ProductI18n;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface ProductI18nRepository extends JpaRepository<ProductI18n, Long> {

    Optional<ProductI18n> findByProductIdAndLangCode(Long productId, String langCode);

    List<ProductI18n> findByProductIdInAndLangCodeIn(List<Long> productIds, List<String> langCodes);

    List<ProductI18n> findByProductId(Long productId);

    void deleteByProductId(Long productId);
}
