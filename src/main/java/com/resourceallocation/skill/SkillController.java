package com.resourceallocation.skill;

import com.resourceallocation.skill.dto.SkillResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/skills")
@RequiredArgsConstructor
public class SkillController {

    private final SkillRepository skillRepository;

    @GetMapping
    public List<SkillResponse> getSkills() {
        return skillRepository.findAll(Sort.by("name"))
                .stream()
                .map(skill -> new SkillResponse(skill.getId(), skill.getName()))
                .toList();
    }
}