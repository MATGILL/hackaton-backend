package fr.istic.hackathon.backend.service.impl;

import fr.istic.hackathon.backend.exception.*;
import fr.istic.hackathon.backend.mapper.EmployeeWithProjectMapper;
import fr.istic.hackathon.backend.mapper.ProfileEmployeeMapper;
import fr.istic.hackathon.backend.mapper.SkillMapper;
import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.ProfileEmployee;
import fr.istic.hackathon.backend.model.Site;
import fr.istic.hackathon.backend.model.Skill;
import fr.istic.hackathon.backend.model.dto.*;
import fr.istic.hackathon.backend.model.dto.EmployeePageDto;
import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.SkillDto;
import fr.istic.hackathon.backend.repository.ProfileEmployeeRepository;
import fr.istic.hackathon.backend.repository.SiteRepository;
import fr.istic.hackathon.backend.repository.SkillRepository;
import fr.istic.hackathon.backend.repository.specification.ProfileEmployeeSpecification;
import fr.istic.hackathon.backend.service.ProfileEmployeeService;
import fr.istic.hackathon.backend.service.util.PageUtils;
import lombok.AllArgsConstructor;
import lombok.NonNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class ProfileEmployeeServiceImpl implements ProfileEmployeeService {

    private final ProfileEmployeeRepository profileEmployeeRepository;
    private final SkillRepository skillRepository;
    private final SiteRepository siteRepository;
    private final ProfileEmployeeMapper profileEmployeeMapper;
    private final EmployeeWithProjectMapper employeeWithProjectMapper;
    private final SkillMapper skillMapper;

    @Override
    public ProfileEmployeeDto getProfileEmployeeById(Long id) {
        return profileEmployeeRepository.getDtoById(id).orElseThrow(() -> new ProfileEmployeeNotFoundException("No profile employee found with is " + id));
    }

    @Override
    @Transactional
    public ProfileEmployeeDto createProfileEmployee(@NonNull ProfileEmployeeDto profileEmployeeDto) {
        Objects.requireNonNull(profileEmployeeDto, "ProfileEmployeeDto ne peut pas être null");
        Site site = siteRepository.findById(profileEmployeeDto.siteDto().id())
                .orElseThrow(() -> new SiteNotFoundException("Site introuvable pour l'id: " + profileEmployeeDto.siteDto().name()));

        if (!Objects.equals(profileEmployeeDto.siteDto().name(), site.getName())) {
            throw new SiteDataMismatchException("Différence détectée pour le site avec ID " + site.getId() +
                    ": valeur reçue = " + profileEmployeeDto.siteDto().name() + ", valeur stockée = " + site.getName());
        }

        List<Skill> skills = profileEmployeeDto.skillDtos().stream().map(skillMapper::toEntity).collect(Collectors.toList());
        skills.forEach(skill -> {
            Skill skillEntity = skillRepository.findById(skill.getId())
                    .orElseThrow(() -> new SkillNotFoundException("Compétence introuvable pour l'id: " + skill.getId()));

            if (!Objects.equals(skillEntity.getKeyword(), skill.getKeyword())) {
                throw new SkillDataMismatchException("Différence détectée pour la compétence avec ID " + skill.getId() +
                        ": valeur reçue = " + skill.getKeyword() + ", valeur stockée = " + skillEntity.getKeyword());
            }
        });


        ProfileEmployee profile = profileEmployeeMapper.toEntity(profileEmployeeDto, site, skills);
        ProfileEmployee saveProfile = profileEmployeeRepository.save(profile);
        return profileEmployeeMapper.toDto(saveProfile);
    }


    @Override
    @Transactional
    public ProfileEmployeeDto putProfileEmployee(Long id, ProfileEmployeeDto profileEmployeeDto) {
        // Vérifier si le profil de l'employé existe
        ProfileEmployee existingProfile = profileEmployeeRepository.findById(id)
                .orElseThrow(() -> new ProfileEmployeeNotFoundException("No profile employee found with id " + id));

        // Récupérer le site existant
        Site site = siteRepository.findById(profileEmployeeDto.siteDto().id())
                .orElseThrow(() -> new SiteNotFoundException("Site introuvable pour l'id: " + profileEmployeeDto.siteDto().id()));

        if (!Objects.equals(profileEmployeeDto.siteDto().name(), site.getName())) {
            throw new SiteDataMismatchException("Différence détectée pour le site avec ID " + site.getId() +
                    ": valeur reçue = " + profileEmployeeDto.siteDto().name() + ", valeur stockée = " + site.getName());
        }

        // Mettre à jour les compétences
        List<Skill> updatedSkills = profileEmployeeDto.skillDtos().stream()
                .map(skillDto -> {
                    if (skillDto.id() != null) {
                        // Si l'ID existe, récupérer la compétence existante
                        Skill existingSkill = skillRepository.findById(skillDto.id())
                                .orElseThrow(() -> new SkillNotFoundException("Compétence introuvable pour l'id: " + skillDto.id()));

                        // Vérifier la correspondance des mots-clés
                        if (!Objects.equals(existingSkill.getKeyword(), skillDto.keyword())) {
                            throw new SkillDataMismatchException("Différence détectée pour la compétence avec ID " + existingSkill.getId() +
                                    ": valeur reçue = " + skillDto.keyword() + ", valeur stockée = " + existingSkill.getKeyword());
                        }

                        return existingSkill;
                    }
                    // Ne rien ajouter pour les compétences sans ID
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // Mettre à jour le profil existant avec les nouvelles données
        existingProfile.setFirstName(profileEmployeeDto.firstName());
        existingProfile.setLastName(profileEmployeeDto.lastName());
        existingProfile.setSite(site);
        existingProfile.setSkills(updatedSkills);

        // Sauvegarder les modifications
        ProfileEmployee updatedProfile = profileEmployeeRepository.save(existingProfile);
        return profileEmployeeMapper.toDto(updatedProfile);
    }


    @Override
    @Transactional
    public EmployeePageDto findAllEmployees(int pageNo, int itemPerPage, String fullName, String orderBy) {

        if (pageNo < 0 || itemPerPage <= 0) {
            throw new PaginationException("Invalid pagination parameters: pageNo should be >= 0 and itemPerPage should be > 0");
        }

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

        List<ProfileEmployeeDto> listDto = pageResult.getContent().stream()
                .map(employee -> {
                    List<SkillDto> keywords = skillRepository.findSkillByEmployeeId(employee.getId());
                    return profileEmployeeMapper.toDto(employee, keywords);
                }).toList();

        return new EmployeePageDto(listDto, pageResult.getTotalElements());
    }

    @Override
    @Transactional
    public EmployeePageDto findFilteredProfiles(List<Long> skills, ExperienceType experience,
                                                LocalDateTime startDate, LocalDateTime endDate,
                                                int pageNo, int itemPerPage) {
        if (pageNo < 0 || itemPerPage <= 0) {
            throw new PaginationException("Invalid pagination parameters: pageNo should be >= 0 and itemPerPage should be > 0");
        }

        // Créer un Pageable à partir des paramètres pageNo et itemPerPage
        Pageable pageable = PageRequest.of(pageNo, itemPerPage);


        // Création de la spécification basée sur les critères de filtrage
        Specification<ProfileEmployee> spec = Specification.where(ProfileEmployeeSpecification.hasExperience(experience))
                .and(ProfileEmployeeSpecification.hasAvailability(startDate, endDate))
                .and(ProfileEmployeeSpecification.hasAllSkills(skills));

        // Récupérer la page d'employés filtrés
        Page<ProfileEmployee> employeePage = profileEmployeeRepository.findAll(spec, pageable);

        // Mapper chaque employé en DTO, avec les compétences associées
        List<ProfileEmployeeDto> employees = employeePage.getContent().stream()
                .map(employee -> {
                    List<SkillDto> keywords = skillRepository.findSkillByEmployeeId(employee.getId());
                    return profileEmployeeMapper.toDto(employee, keywords);
                })
                .collect(Collectors.toList());

        // Retourner un EmployeePageDto avec la liste des employés et le nombre maximal de pages
        return new EmployeePageDto(employees, employeePage.getTotalElements());
    }

    @Override
    public List<EmployeeWithProjectDto> getProjectByEmployeeId(Long id) {
        if(!profileEmployeeRepository.existsById(id)) {
            throw new ProfileEmployeeNotFoundException("No profile employee found with is " + id);
        }

        return profileEmployeeRepository.getEmployeeAssignByProjectId(id)
                .stream()
                .map(employeeWithProjectMapper::toDto)
                .toList();
    }


}
