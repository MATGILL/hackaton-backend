package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exception.ProfileEmployeeNotFoundException;
import fr.istic.hackathon.backend.mapper.ProfileEmployeeMapper;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;

import fr.istic.hackathon.backend.error.SiteNotFoundException;
import fr.istic.hackathon.backend.error.SkillNotFoundException;
import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.repository.SiteRepository;
import fr.istic.hackathon.backend.repository.SkillRepository;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import fr.istic.hackathon.backend.service.util.PageUtils;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
@AllArgsConstructor
public class ProfileEmployeeServiceImpl implements ProfileEmployeeService {

    private final ProfileEmployeeRepository profileEmployeeRepository;
    private SkillRepository skillRepository;
    private SiteRepository siteRepository;
    private ProfileEmployeeMapper profileEmployeeMapper;

    @Override
    public ProfileEmployeeDto getProfileEmployeeById(Long id) {
        return profileEmployeeRepository.getDtoById(id).orElseThrow(() -> new ProfileEmployeeNotFoundException("No profile employee found with is " + id));

    }


    @Override
    public void createProfileEmployee(@NonNull ProfileEmployeeDto profileEmployeeDto) {
        Objects.requireNonNull(profileEmployeeDto, "ProfileEmployeeDto ne peut pas être null");
        Site site = siteRepository.findSiteByName(profileEmployeeDto.siteName())
                .orElseThrow(() -> new SiteNotFoundException("Site introuvable pour le nom: " + profileEmployeeDto.siteName()));

        List<String> keywords = profileEmployeeDto.skillKeywords();
        List<Skill> skills = skillRepository.findSkillsByKeywords(keywords);

        if (skills.size() != keywords.size()) {
            List<String> foundKeywords = skills.stream()
                    .map(Skill::getKeyword)
                    .toList();
            List<String> missingKeywords = keywords.stream()
                    .filter(keyword -> !foundKeywords.contains(keyword))
                    .toList();

            if (!missingKeywords.isEmpty()) {
                throw new SkillNotFoundException("Compétence introuvable pour le mot-clé: " + missingKeywords.getFirst());
            }
        }

        ProfileEmployee profileEmployee = new ProfileEmployee();
        profileEmployee.setFirstName(profileEmployeeDto.firstName());
        profileEmployee.setLastName(profileEmployeeDto.lastName());
        profileEmployee.setMail(profileEmployeeDto.mail());
        profileEmployee.setExperienceYears(profileEmployeeDto.experienceYears());
        profileEmployee.setSite(site);
        profileEmployee.setSkills(skills);
        profileEmployeeRepository.save(profileEmployee);
    }

    @Override
    @Transactional
    public EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy) {
        Sort sort = orderBy.equalsIgnoreCase("desc")
                ? Sort.by("firstName").descending()
                : Sort.by("firstName").ascending();
        Pageable pageable = PageRequest.of(pageNo, itemPerPage, sort);
        Page<ProfileEmployee> pageResult;

        String trimmedName = fullName == null ? "" : fullName.trim();
        String[] nameParts = trimmedName.split("\\s+");

        if (nameParts.length >= 2) {
            Page<ProfileEmployee> pageResult1 = profileEmployeeRepository.findEmployeePageDtoByFirstnameAndLastname(nameParts[0], nameParts[1], pageable);
            Page<ProfileEmployee> pageResult2 = profileEmployeeRepository.findEmployeePageDtoByFirstnameAndLastname(nameParts[1], nameParts[0], pageable);
            pageResult = PageUtils.mergePages(pageResult1, pageResult2);
        } else {
            pageResult = profileEmployeeRepository.findEmployeePageDtoByFullName(trimmedName, pageable);
        }

        // ⚡ Utilisation de MapStruct pour le mapping propre
        List<ProfileEmployeeDto> listDto = pageResult.getContent().stream()
                .map(profileEmployeeMapper::toDto)
                .toList();

        return new EmployeePageDto(listDto, pageResult.getTotalPages());
    }

}
