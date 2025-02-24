package fr.istic.hackathon.backend.controller;

import fr.istic.hackathon.backend.model.dto.UserInfoDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@RestController
@RequestMapping("/api/v1/user-info/")
@Tag(name = "User information")
@AllArgsConstructor
public class UserInfoController {

    private final Logger logger = Logger.getLogger(UserInfoController.class.getName());

    @Operation(summary = "Token user information")
    @RequestMapping(
            method = RequestMethod.GET,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('HR') or hasRole('CTO')")
    public UserInfoDto getUserInfo(Authentication authentication, JwtAuthenticationToken token) {

        List<String> roles = authentication.getAuthorities().stream()
                .map(auth -> auth.getAuthority().replaceFirst("ROLE_", "").toUpperCase())
                .toList();

        if (roles.contains("HR") == roles.contains("CTO")) {
            logger.log(Level.SEVERE, "Keycloak roles error : " + String.join(", ", roles));
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Token Role exception.");
        }

        String role = roles.contains("HR")? "HR" : "CTO";
        String username = (String) token.getTokenAttributes().get("preferred_username");
        String email = (String) token.getTokenAttributes().get("email");

        return new UserInfoDto(authentication.getName(), username, email, role);
    }

}
