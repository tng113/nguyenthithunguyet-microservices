package com.example.billingservice.service;

import com.example.billingservice.entity.ClinicServiceItem;
import com.example.billingservice.repository.ClinicServiceItemRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ClinicServiceItemService {

    private static final Logger log = LoggerFactory.getLogger(ClinicServiceItemService.class);

    private final ClinicServiceItemRepository repository;

    public ClinicServiceItemService(ClinicServiceItemRepository repository) {
        this.repository = repository;
    }

    public List<ClinicServiceItem> getAll(String keyword, ClinicServiceItem.Category category, Boolean active) {
        String normalizedKeyword = (keyword == null || keyword.isBlank()) ? null : keyword.trim();
        if (normalizedKeyword == null && category == null && active == null) {
            return repository.findAll();
        }
        return repository.searchList(normalizedKeyword, category, active);
    }

    public ClinicServiceItem getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy dịch vụ phòng khám"));
    }

    public ClinicServiceItem create(ClinicServiceItem item) {
        item.setId(null);
        repository.findByCode(item.getCode())
                .ifPresent(existing -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Mã dịch vụ đã tồn tại");
                });
        ClinicServiceItem saved = repository.save(item);
        log.info("Tạo dịch vụ khám code={}, name={}", saved.getCode(), saved.getName());
        return saved;
    }

    public ClinicServiceItem update(Long id, ClinicServiceItem input) {
        ClinicServiceItem existing = getById(id);
        repository.findByCode(input.getCode())
                .filter(other -> !other.getId().equals(id))
                .ifPresent(other -> {
                    throw new ResponseStatusException(
                            HttpStatus.CONFLICT, "Mã dịch vụ đã tồn tại");
                });
        existing.setCode(input.getCode());
        existing.setName(input.getName());
        existing.setCategory(input.getCategory());
        existing.setUnitPrice(input.getUnitPrice());
        existing.setDescription(input.getDescription());
        existing.setActive(input.isActive());
        return repository.save(existing);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
        log.info("Đã xóa dịch vụ khám id={}", id);
    }
}
