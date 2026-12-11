package com.example.employeeservice.repository;

import com.example.employeeservice.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    @Query("""
            select e from Employee e
            where (:keyword is null or lower(e.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(coalesce(e.specialty, '')) like lower(concat('%', :keyword, '%')))
              and (:role is null or upper(e.role) = upper(:role))
              and (:active is null or e.active = :active)
            order by e.id desc
            """)
    List<Employee> searchList(
            @Param("keyword") String keyword,
            @Param("role") String role,
            @Param("active") Boolean active);

    @Query("""
            select e from Employee e
            where (:keyword is null or lower(e.fullName) like lower(concat('%', :keyword, '%'))
                   or lower(coalesce(e.specialty, '')) like lower(concat('%', :keyword, '%')))
              and (:role is null or upper(e.role) = upper(:role))
              and (:active is null or e.active = :active)
            """)
    Page<Employee> searchPage(
            @Param("keyword") String keyword,
            @Param("role") String role,
            @Param("active") Boolean active,
            Pageable pageable);
}
