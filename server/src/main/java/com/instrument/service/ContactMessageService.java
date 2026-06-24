package com.instrument.service;

import com.instrument.entity.ContactMessage;
import com.instrument.repository.ContactMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ContactMessageService {
    private final ContactMessageRepository contactMessageRepository;

    /**
     * 保存联系表单消息
     */
    @Transactional
    public ContactMessage saveMessage(ContactMessage contactMessage) {
        return contactMessageRepository.save(contactMessage);
    }

    /**
     * 获取所有联系消息，按创建时间降序排列
     */
    @Transactional(readOnly = true)
    public List<ContactMessage> getAllMessages() {
        return contactMessageRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * 分页获取所有联系消息
     */
    @Transactional(readOnly = true)
    public Page<ContactMessage> getAllMessages(Pageable pageable) {
        return contactMessageRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    /**
     * 按处理状态获取联系消息
     */
    @Transactional(readOnly = true)
    public List<ContactMessage> getMessagesByProcessedStatus(boolean processed) {
        return contactMessageRepository.findByProcessedOrderByCreatedAtDesc(processed);
    }

    /**
     * 按处理状态分页获取联系消息
     */
    @Transactional(readOnly = true)
    public Page<ContactMessage> getMessagesByProcessedStatus(boolean processed, Pageable pageable) {
        return contactMessageRepository.findByProcessedOrderByCreatedAtDesc(processed, pageable);
    }

    /**
     * 获取单个消息详情
     */
    @Transactional(readOnly = true)
    public Optional<ContactMessage> getMessageById(Long id) {
        return contactMessageRepository.findById(id);
    }

    /**
     * 统计所有消息数量
     */
    @Transactional(readOnly = true)
    public long countAllMessages() {
        return contactMessageRepository.count();
    }

    /**
     * 按处理状态统计消息数量
     */
    @Transactional(readOnly = true)
    public long countByProcessedStatus(boolean processed) {
        return contactMessageRepository.countByProcessed(processed);
    }

    /**
     * 标记消息为已处理
     */
    @Transactional
    public ContactMessage markAsProcessed(Long id, String processedBy, String notes) {
        ContactMessage message = contactMessageRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Invalid message ID: " + id));
        message.setProcessed(true);
        message.setProcessedAt(java.time.LocalDateTime.now());
        message.setProcessedBy(processedBy);
        message.setNotes(notes);
        return contactMessageRepository.save(message);
    }
}