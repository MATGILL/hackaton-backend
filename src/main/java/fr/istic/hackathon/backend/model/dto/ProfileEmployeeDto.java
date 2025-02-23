package fr.istic.hackathon.backend.model.dto;

import jakarta.annotation.Nonnull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ProfileEmployeeDto(
        Long id,
        String firstName,
        String lastName,
        String mail,
        List<SkillDto> skillDtos,
        Integer experienceYears,
        SiteDto siteDto) {

    public static final String ID_ALIAS = "id_profile_employee";
    public static final String FIRST_NAME_ALIAS = "firstname";
    public static final String LAST_NAME_ALIAS = "lastname";
    public static final String MAIL_ALIAS = "mail";
    public static final String SKILL_ID_ALIAS = "id_skill";
    public static final String SKILL_KEYWORD_ALIAS = "skill_keyword";
    public static final String EXPERIENCE_YEAR_ALIAS = "experience_year";
    public static final String SITE_ID_ALIAS = "id_site";
    public static final String SITE_NAME_ALIAS = "site_name";

    public ProfileEmployeeDto(@Nonnull Object[] tuples, @Nonnull Map<String, Integer> aliasToIndexMap, SkillDto skillDto) {
        this(
                (Long) tuples[aliasToIndexMap.get(ID_ALIAS)],
                (String) tuples[aliasToIndexMap.get(FIRST_NAME_ALIAS)],
                (String) tuples[aliasToIndexMap.get(LAST_NAME_ALIAS)],
                (String) tuples[aliasToIndexMap.get(MAIL_ALIAS)],
                new ArrayList<>(), // Initialize with an empty list
                (Integer) tuples[aliasToIndexMap.get(EXPERIENCE_YEAR_ALIAS)],
                new SiteDto(
                        (Long) tuples[aliasToIndexMap.get(SITE_ID_ALIAS)],
                        (String) tuples[aliasToIndexMap.get(SITE_NAME_ALIAS)]
                )

        );

        this.skillDtos.add(skillDto);
    }

    public ProfileEmployeeDto concat(ProfileEmployeeDto profileEmployeeDto) {
        if (!this.equals(profileEmployeeDto)) {
            throw new IllegalArgumentException("ProfileEmployee dto is not the same");
        }
        this.skillDtos.addAll(profileEmployeeDto.skillDtos);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileEmployeeDto that = (ProfileEmployeeDto) o;
        return Objects.equals(id, that.id) && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName) && Objects.equals(mail, that.mail) && Objects.equals(experienceYears, that.experienceYears) && Objects.equals(siteDto, that.siteDto);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, mail, skillDtos, experienceYears, siteDto);
    }
}
