package com.instrument.service;

import com.instrument.entity.SocialLink;
import com.instrument.repository.SocialLinkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class SocialLinkService {
    private final SocialLinkRepository repo;

    public SocialLinkService(SocialLinkRepository repo) { this.repo = repo; }

    public List<SocialLink> getAll() { return repo.findAllByOrderBySortOrderAsc(); }

    public List<SocialLink> getVisible() { return repo.findByVisibleTrueOrderBySortOrderAsc(); }

    public Optional<SocialLink> getById(Long id) { return repo.findById(id); }

    public SocialLink save(SocialLink link) { return repo.save(link); }

    public void delete(Long id) { repo.deleteById(id); }

    public void toggleVisible(Long id) {
        repo.findById(id).ifPresent(link -> {
            link.setVisible(!link.isVisible());
            repo.save(link);
        });
    }

    public void updateOrder(List<Long> ids) {
        for (int i = 0; i < ids.size(); i++) {
            final int order = i;
            repo.findById(ids.get(i)).ifPresent(link -> {
                link.setSortOrder(order);
                repo.save(link);
            });
        }
    }
}
