package com.resourceallocation.designation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DesignationRepository extends JpaRepository<Designation, Long> {

    List<Designation> findAllByOrderByNameAsc();
}