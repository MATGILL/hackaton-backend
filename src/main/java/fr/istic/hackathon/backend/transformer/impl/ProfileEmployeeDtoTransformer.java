package fr.istic.hackathon.backend.transformer.impl;

import fr.istic.hackathon.backend.model.dto.ProfileEmployeeDto;
import fr.istic.hackathon.backend.model.dto.SkillDto;
import fr.istic.hackathon.backend.transformer.AbstractResultTransformer;
import jakarta.annotation.Nonnull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

/**
 * ResultTransformer, which take the result of the query and take care of aggregate it.
 */
public final class ProfileEmployeeDtoTransformer extends AbstractResultTransformer<ProfileEmployeeDto> {

    private static final Logger LOGGER = Logger.getLogger(ProfileEmployeeDtoTransformer.class.getName());
    private final Map<Long, ProfileEmployeeDto> profileEmployeeDtoMap = new LinkedHashMap<>();

    public ProfileEmployeeDtoTransformer() {
        super(LOGGER);
    }

    /**
     * @return a ProfileEmployeeDto
     */
    @Override
    protected ProfileEmployeeDto transformTuple() {
        long profileEmployeeId = getTupleValue(ProfileEmployeeDto.ID_ALIAS, Long.class);
        //gather info to build a skillDto à chaque ligne
        Long skillId = getTupleValue(ProfileEmployeeDto.SKILL_ID_ALIAS, Long.class);
        String skillKeyword = getTupleValue(ProfileEmployeeDto.SKILL_KEYWORD_ALIAS, String.class);
        return profileEmployeeDtoMap.merge(profileEmployeeId, new ProfileEmployeeDto(super.tuples, aliasToIndexMap, new SkillDto(skillId, skillKeyword)), ProfileEmployeeDto::concat);
    }

    @Override
    public List<ProfileEmployeeDto> transformList(@Nonnull List<ProfileEmployeeDto> resultList) {
        return new ArrayList<>(profileEmployeeDtoMap.values());
    }
}