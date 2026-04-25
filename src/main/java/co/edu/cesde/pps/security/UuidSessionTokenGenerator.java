package co.edu.cesde.pps.security;

import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidSessionTokenGenerator implements SessionTokenGenerator {

    @Override
    public String generateToken() {
        return UUID.randomUUID().toString().replace("-", "");
    }
}
