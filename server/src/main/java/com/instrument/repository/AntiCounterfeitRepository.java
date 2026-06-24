package com.instrument.repository;

import com.instrument.entity.AntiCounterfeit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AntiCounterfeitRepository extends JpaRepository<AntiCounterfeit, Long>, JpaSpecificationExecutor<AntiCounterfeit> {

    boolean existsByCode(String code);

    AntiCounterfeit findByCode(String code);

    long countByStatus(AntiCounterfeit.AntiCounterfeitStatus status);

    @Query("SELECT COUNT(a) FROM AntiCounterfeit a WHERE a.queryCount > :queryCount AND a.createTime >= :startOfDay")
    long countByQueryCountGreaterThanAndCreateTimeAfter(
            @Param("queryCount") int queryCount,
            @Param("startOfDay") LocalDateTime startOfDay);

    long countByCreateTimeBetween(LocalDateTime start, LocalDateTime end);

    @Query("SELECT COUNT(a) FROM AntiCounterfeit a WHERE a.status = :status AND a.createTime <= :before")
    long countByStatusAndCreateTimeBefore(
            @Param("status") AntiCounterfeit.AntiCounterfeitStatus status,
            @Param("before") LocalDateTime before);

    long countByCreateTimeBefore(LocalDateTime before);
}