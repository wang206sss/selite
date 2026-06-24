package com.instrument.repository;

import com.instrument.entity.GiftPackage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GiftPackageRepository extends JpaRepository<GiftPackage, Long> {
}
