package fr.istic.hackathon.backend.services;

import fr.istic.hackathon.backend.model.ExperienceType;
import fr.istic.hackathon.backend.model.dto.query.CreateTemplateQueryDto;
import fr.istic.hackathon.backend.model.dto.query.TemplateQueryDto;
import fr.istic.hackathon.backend.service.TemplateQueryService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.jdbc.JdbcTestUtils;
import org.springframework.web.client.HttpServerErrorException;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest
@TestPropertySource(
        locations = "classpath:application-integration-test.properties"
)
class TemplateServiceTests {

    @Autowired
    private TemplateQueryService templateQueryService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final String CTO_ID = "b1128b1f-2b9e-4231-a338-721f8137e828";

    @BeforeEach
    public void setUp() {
        // Set up the security context
        setUpContext(CTO_ID);
    }

    @AfterEach
    public void tearDown() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate, "template_query_profile", "template_query_profile_with_skill");
    }


    @Test
    void createTemplate() {
        CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.TEN_YEARS,
                LocalDateTime.of(2025, 5, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );

        TemplateQueryDto template = templateQueryService.createTemplate(dto);

        // Verify data created
        assertEquals(dto.name(), template.name());
        assertEquals(dto.minExpectedExperience(), template.minExpectedExperience());
        assertEquals(dto.startDate(), template.startDate());
        assertEquals(dto.endDate(), template.endDate());
        assertEquals(dto.skills(), template.skills());


        // Load
        TemplateQueryDto result = templateQueryService.getTemplateById(template.id());
        assertEquals(dto.name(), result.name());
        assertEquals(dto.minExpectedExperience(), result.minExpectedExperience());
        assertEquals(dto.startDate(), result.startDate());
        assertEquals(dto.endDate(), result.endDate());
        assertEquals(dto.skills(), result.skills());
    }

    @Test
    void getTemplateById() {
        CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.FIVE_YEARS,
                LocalDateTime.of(2025, 4, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );
        Long templateId = templateQueryService.createTemplate(dto).id();

        // Load
        TemplateQueryDto result = templateQueryService.getTemplateById(templateId);
        assertEquals(dto.name(), result.name());
        assertEquals(dto.minExpectedExperience(), result.minExpectedExperience());
        assertEquals(dto.startDate(), result.startDate());
        assertEquals(dto.endDate(), result.endDate());
        assertEquals(dto.skills(), result.skills());
    }

    @Test
    void deleteTemplateById() {
        CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.FIVE_YEARS,
                LocalDateTime.of(2025, 4, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );
        Long templateId = templateQueryService.createTemplate(dto).id();
        assertDoesNotThrow(() -> templateQueryService.getTemplateById(templateId));

        templateQueryService.deleteTemplateById(templateId);
        assertThrows(HttpServerErrorException.class, () -> templateQueryService.getTemplateById(templateId));
    }



    @Test
    void getAllTemplates() {
        ArrayList<Long> templatesId = new ArrayList<>();

        int nbTemplates = 5;

        for (int i = 1; i <= nbTemplates; i++) {
            CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                    "Search senior java",
                    ExperienceType.FIVE_YEARS,
                    LocalDateTime.of(2025, 4, 20, 0, 0),
                    LocalDateTime.of(2025, 5, i, 0, 0),
                    new ArrayList<>()
            );
            templatesId.add(templateQueryService.createTemplate(dto).id());
        }

        List<TemplateQueryDto> result = templateQueryService.getTemplates();
        assertEquals(nbTemplates, result.size());

        List<Long> resultIds = result.stream().map(TemplateQueryDto::id).toList();
        assertEquals(templatesId, resultIds);

    }



    @Test
    void deleteTemplateAuthentication() {
        CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.FIVE_YEARS,
                LocalDateTime.of(2025, 4, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );
        Long templateId = templateQueryService.createTemplate(dto).id();
        assertDoesNotThrow(() -> templateQueryService.getTemplateById(templateId));

        // change cto authenticated
        setUpContext("b1128b1f-2b9e-7777-a338-848f8137e828");

        assertThrows(HttpServerErrorException.class, () -> templateQueryService.deleteTemplateById(templateId));
    }


    @Test
    void getTemplateAuthentication() {
        CreateTemplateQueryDto dto = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.FIVE_YEARS,
                LocalDateTime.of(2025, 4, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );
        Long templateId = templateQueryService.createTemplate(dto).id();
        assertDoesNotThrow(() -> templateQueryService.getTemplateById(templateId));

        // change cto authenticated
        setUpContext("b1128b1f-2b9e-7777-a338-848f8137e828");

        assertThrows(HttpServerErrorException.class, () -> templateQueryService.getTemplateById(templateId));
    }

    @Test
    void getTemplatesVisibility() {
        CreateTemplateQueryDto notOwned = new CreateTemplateQueryDto(
                "Search senior java",
                ExperienceType.FIVE_YEARS,
                LocalDateTime.of(2025, 4, 1, 0, 0),
                LocalDateTime.of(2025, 5, 20, 0, 0),
                new ArrayList<>()
        );
        Long notOwnedTemplateId = templateQueryService.createTemplate(notOwned).id();
        assertEquals(List.of(notOwnedTemplateId), templateQueryService.getTemplates().stream().map(TemplateQueryDto::id).toList());

        // change cto authenticated
        setUpContext("b1128b1f-2b9e-7777-a338-848f8137e828");

        // Not visible
        assertEquals(List.of(), templateQueryService.getTemplates().stream().map(TemplateQueryDto::id).toList());
    }




    private void setUpContext(String id) {
        Jwt jwt = new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(120),
                Map.of("alg", "none"),          // header
                Map.of("sub", id)                   // claims
        );
        List<SimpleGrantedAuthority> grantedAuthorities = List.of(new SimpleGrantedAuthority("ROLE_CTO"));
        Authentication authentication = new JwtAuthenticationToken(jwt, grantedAuthorities);
        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(authentication);
    }

}
