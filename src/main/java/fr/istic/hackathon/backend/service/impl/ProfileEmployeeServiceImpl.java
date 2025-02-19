package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exceptions.ProfileEmployeeNotFoundException;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import lombok.AllArgsConstructor;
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
    private ProfileEmployeeRepository profileEmployeeRepository;
    private SkillRepository skillRepository;
    private SiteRepository siteRepository;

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
    public EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy) {
        Sort sort = orderBy.equalsIgnoreCase("desc")
                ? Sort.by("firstName").descending()
                : Sort.by("firstName").ascending();
        Pageable pageable = PageRequest.of(pageNo, itemPerPage, sort);
        Page<ProfileEmployeeDto> pageResult;

        String trimmedName = fullName == null ? "" : fullName.trim();
        String[] nameParts = trimmedName.split("\\s+");

        if (nameParts.length >= 2) {
            // If fullName is composite (e.g., "John Doe"), we can search by first and last name.
            Page<ProfileEmployeeDto> pageResult1 = profileEmployeeRepository.findEmployeePageDtoByFirstnameAndLastname(nameParts[0], nameParts[1], pageable);
            Page<ProfileEmployeeDto> pageResult2 = profileEmployeeRepository.findEmployeePageDtoByFirstnameAndLastname(nameParts[1], nameParts[0], pageable);

            pageResult = PageUtils.mergePages(pageResult1, pageResult2);
        } else {
            // If only one token is provided, use the fullName search
            pageResult = profileEmployeeRepository.findEmployeePageDtoByFullName(trimmedName, pageable);
        }

        return new EmployeePageDto(pageResult.getContent(), pageResult.getTotalPages());
    }

}
