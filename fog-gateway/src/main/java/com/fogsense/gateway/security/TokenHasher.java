package com.fogsense.gateway.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public final class TokenHasher {

    private static final BCryptPasswordEncoder encoder =
        new BCryptPasswordEncoder();

    private TokenHasher() {}

    public static String hash(String token) {
        return encoder.encode(token);
    }

    public static boolean matches(
            String token,
            String tokenHash) {

        if (token == null) {
            return false;
        }

        return encoder.matches(token, tokenHash);
    }
}