package com.resourceallocation.designation;

import com.resourceallocation.designation.dto.DesignationResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/designations")
@RequiredArgsConstructor
public class DesignationController {

    private final DesignationRepository designationRepository;

    @GetMapping
    public List<DesignationResponse> getDesignations() {
        return designationRepository.findAllByOrderByNameAsc()
                .stream()
                .map(designation -> new DesignationResponse(designation.getId(), designation.getName()))
                .toList();
    }
}