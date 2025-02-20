package fr.istic.hackathon.backend.model.dto;

import jakarta.annotation.Nonnull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * DTO for {@link fr.istic.hackathon.backend.model.ProfileEmployee}
 */
public record ProfileEmployeeDto(
        Long id,
        String firstName,
        String lastName,
        String mail,
        List<String> skillKeywords,
        Integer experienceYears,
        String siteName) {

    public static final String ID_ALIAS = "id_profile_employee";
    public static final String FIRST_NAME_ALIAS = "firstname";
    public static final String LAST_NAME_ALIAS = "lastname";
    public static final String MAIL_ALIAS = "mail";
    public static final String SKILL_KEYWORD_ALIAS = "skill_keyword";
    public static final String EXPERIENCE_YEAR_ALIAS = "experience_year";
    public static final String SITE_NAME_ALIAS = "site";

    public ProfileEmployeeDto(@Nonnull Object[] tuples, @Nonnull Map<String, Integer> aliasToIndexMap) {
        this(
                (Long) tuples[aliasToIndexMap.get(ID_ALIAS)],
                (String) tuples[aliasToIndexMap.get(FIRST_NAME_ALIAS)],
                (String) tuples[aliasToIndexMap.get(LAST_NAME_ALIAS)],
                (String) tuples[aliasToIndexMap.get(MAIL_ALIAS)],
                new ArrayList<>(List.of((String) tuples[aliasToIndexMap.get(SKILL_KEYWORD_ALIAS)])),
                (Integer) tuples[aliasToIndexMap.get(EXPERIENCE_YEAR_ALIAS)],
                (String) tuples[aliasToIndexMap.get(SITE_NAME_ALIAS)]
        );
    }

    /**
     * This method takes another profileEmployeeDto, which may contain different values on all collection attributes and adds them to itself
     *
     * @param profileEmployeeDto another profileEmployee dto with all the non-collection fields supposed to be equals
     * @return this profileEmployeeDto updated
     */
    public ProfileEmployeeDto concat(ProfileEmployeeDto profileEmployeeDto) {
        if (!this.equals(profileEmployeeDto)) {
            throw new IllegalArgumentException("ProfileEmployee dto is not the same");
        }
        skillKeywords.addAll(profileEmployeeDto.skillKeywords);
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ProfileEmployeeDto that = (ProfileEmployeeDto) o;
        return Objects.equals(id, that.id) && Objects.equals(firstName, that.firstName) && Objects.equals(lastName, that.lastName) && Objects.equals(mail, that.mail) && Objects.equals(experienceYears, that.experienceYears) && Objects.equals(siteName, that.siteName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, firstName, lastName, mail, skillKeywords, experienceYears, siteName);
    }
}