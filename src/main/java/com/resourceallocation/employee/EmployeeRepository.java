package com.resourceallocation.employee;

import com.resourceallocation.common.enums.EmploymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {

    Optional<Employee> findByEmployeeCode(String employeeCode);

    boolean existsByEmployeeCode(String employeeCode);

    Optional<Employee> findByUserId(Long userId);

    @Query(value = "SELECT nextval('emp_code_seq')", nativeQuery = true)
    Long getNextEmployeeCodeSequence();

    @Query("""
            SELECT DISTINCT e
            FROM Employee e
            JOIN e.user u
            JOIN u.roles r
            WHERE e.employmentStatus = :status
              AND r.name IN :roles
            ORDER BY e.firstName, e.lastName
            """)
    List<Employee> findEligibleProjectOwners(@Param("status") EmploymentStatus status,
                                             @Param("roles") Collection<String> roles);

    List<Employee> findByEmploymentStatusOrderByFirstNameAscLastNameAscIdAsc(EmploymentStatus employmentStatus);

    List<Employee> findAllByOrderByFirstNameAscLastNameAscIdAsc();
}
