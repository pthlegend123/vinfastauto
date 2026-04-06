package com.graduation.project.ecommerce.vinfastauto.configs.security;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    /** Base64-encoded HMAC secret key */
    private String secret;

    /** Token expiration in milliseconds (default 7 ngày) */
    private long expiration = 604800000L;
}
