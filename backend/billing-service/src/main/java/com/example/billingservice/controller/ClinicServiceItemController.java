package com.example.billingservice.controller;

import com.example.billingservice.dto.ClinicServiceItemRequest;
import com.example.billingservice.dto.ClinicServiceItemResponse;
import com.example.billingservice.entity.ClinicServiceItem;
import com.example.billingservice.service.ClinicServiceItemService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clinic-services")
public class ClinicServiceItemController {

    private final ClinicServiceItemService service;

    public ClinicServiceItemController(ClinicServiceItemService service) {
        this.service = service;
    }

    @GetMapping
    public List<ClinicServiceItemResponse> getAll(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) ClinicServiceItem.Category category,
            @RequestParam(required = false) Boolean active) {
        return service.getAll(keyword, category, active).stream()
                .map(ClinicServiceItemResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ClinicServiceItemResponse getById(@PathVariable Long id) {
        return ClinicServiceItemResponse.from(service.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClinicServiceItemResponse create(@Valid @RequestBody ClinicServiceItemRequest request) {
        return ClinicServiceItemResponse.from(service.create(toEntity(request)));
    }

    @PutMapping("/{id}")
    public ClinicServiceItemResponse update(
            @PathVariable Long id,
            @Valid @RequestBody ClinicServiceItemRequest request) {
        return ClinicServiceItemResponse.from(service.update(id, toEntity(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private ClinicServiceItem toEntity(ClinicServiceItemRequest request) {
        ClinicServiceItem item = new ClinicServiceItem();
        item.setCode(request.code().trim().toUpperCase());
        item.setName(request.name().trim());
        item.setCategory(request.category());
        item.setUnitPrice(request.unitPrice());
        item.setDescription(request.description() != null ? request.description().trim() : null);
        item.setActive(request.active() == null || request.active());
        return item;
    }
}
