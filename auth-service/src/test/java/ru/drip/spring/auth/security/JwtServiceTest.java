package ru.drip.spring.auth.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import ru.drip.spring.auth.domain.User;

class JwtServiceTest {
    @Test
    void generatesTokenWithEmailSubject() {
        JwtService jwtService = new JwtService("0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef", 60);
        User user = new User();
        user.setEmail("anna@example.com");
        user.setFirstName("Anna");
        user.setLastName("Ivanova");

        String token = jwtService.generate(user);

        assertThat(jwtService.extractEmail(token)).isEqualTo("anna@example.com");
    }
}
