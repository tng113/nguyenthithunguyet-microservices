package com.example.billingservice.repository;

import com.example.billingservice.entity.ClinicServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClinicServiceItemRepository extends JpaRepository<ClinicServiceItem, Long> {

    Optional<ClinicServiceItem> findByCode(String code);

    @Query("""
            select c from ClinicServiceItem c
            where (:keyword is null
                   or lower(c.name) like lower(concat('%', :keyword, '%'))
                   or lower(c.code) like lower(concat('%', :keyword, '%')))
              and (:category is null or c.category = :category)
              and (:active is null or c.active = :active)
            order by c.id desc
            """)
    List<ClinicServiceItem> searchList(
            @Param("keyword") String keyword,
            @Param("category") ClinicServiceItem.Category category,
            @Param("active") Boolean active);
}
