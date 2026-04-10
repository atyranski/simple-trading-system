package com.atyranski.trading.infrastructure.input.web.property;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.core.config.plugins.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Getter
@Setter
@Component
@Validated
@ConfigurationProperties(prefix = "infrastructure.web.security")
public class WebSecurityProperties {

    @Valid
    @NotNull
    private UsernamePasswordCredentials actuator;

    @Valid
    @NotNull
    private UsernamePasswordCredentials swagger;

    @NotBlank(message = "The application API key is missing.")
    @Pattern(
            regexp = "^(?!undefined$).+",
            message = "The application API key has to be overridden. Fix application properties"
    )
    private String apiKey;

    @Getter
    @Setter
    public static class UsernamePasswordCredentials {

        @NotBlank(message = "The username value is missing.")
        @Pattern(
                regexp = "^(?!undefined$).+",
                message = "The username has to be overridden. Fix application properties"
        )
        private String username;

        @NotBlank(message = "The password value is missing.")
        @Pattern(
                regexp = "^(?!undefined$).+",
                message = "The password has to be overridden. Fix application properties"
        )
        private String password;

    }

}
