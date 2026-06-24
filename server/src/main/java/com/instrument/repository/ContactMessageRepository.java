package com.instrument.repository;

import com.instrument.entity.ContactMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ContactMessageRepository extends JpaRepository<ContactMessage, Long> {
    // 按创建时间降序查询所有消息
    List<ContactMessage> findAllByOrderByCreatedAtDesc();

    // 按处理状态和创建时间查询
    List<ContactMessage> findByProcessedOrderByCreatedAtDesc(boolean processed);

    // 分页查询所有消息
    Page<ContactMessage> findAllByOrderByCreatedAtDesc(Pageable pageable);

    // 按处理状态分页查询
    Page<ContactMessage> findByProcessedOrderByCreatedAtDesc(boolean processed, Pageable pageable);

    // 统计所有消息数量
    long countAllBy();

    // 按处理状态统计
    long countByProcessed(boolean processed);
}