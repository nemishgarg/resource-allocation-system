package com.resourceallocation.project;

import com.resourceallocation.allocation.ResourceAllocation;
import com.resourceallocation.common.entity.AuditEntity;
import com.resourceallocation.common.enums.ProjectStatus;
import com.resourceallocation.employee.Employee;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "projects")
public class Project extends AuditEntity {

    @Column(nullable = false, unique = true)
    private String projectCode;

    @Column(nullable = false)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProjectStatus status;

    @Column(nullable = false)
    private LocalDate startDate;

    private LocalDate targetEndDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_owner_id", nullable = false)
    private Employee owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private Employee createdBy;

    @OneToMany(mappedBy = "project", fetch = FetchType.LAZY)
    private List<ProjectRequirement> requirements;

    @OneToMany(mappedBy = "project", fetch = FetchType.LAZY)
    private List<ResourceAllocation> allocations;
}