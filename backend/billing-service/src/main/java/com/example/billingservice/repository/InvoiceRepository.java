package com.example.billingservice.repository;

import com.example.billingservice.entity.Invoice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Optional<Invoice> findByAppointmentId(Long appointmentId);

    List<Invoice> findByStatus(Invoice.Status status);

    @Query("""
            select i from Invoice i
            where (:status is null or i.status = :status)
              and (:patientId is null or i.patientId = :patientId)
              and (:appointmentId is null or i.appointmentId = :appointmentId)
              and (:keyword is null or lower(i.invoiceCode) like lower(concat('%', :keyword, '%')))
            order by i.createdAt desc
            """)
    List<Invoice> searchList(
            @Param("status") Invoice.Status status,
            @Param("patientId") Long patientId,
            @Param("appointmentId") Long appointmentId,
            @Param("keyword") String keyword);

    @Query("""
            select i from Invoice i
            where (:status is null or i.status = :status)
              and (:patientId is null or i.patientId = :patientId)
              and (:keyword is null or lower(i.invoiceCode) like lower(concat('%', :keyword, '%')))
            """)
    Page<Invoice> searchPage(
            @Param("status") Invoice.Status status,
            @Param("patientId") Long patientId,
            @Param("keyword") String keyword,
            Pageable pageable);

    long countByStatus(Invoice.Status status);

    @Query("select coalesce(sum(i.totalAmount), 0) from Invoice i where i.status = :status")
    BigDecimal sumTotalByStatus(@Param("status") Invoice.Status status);
}
