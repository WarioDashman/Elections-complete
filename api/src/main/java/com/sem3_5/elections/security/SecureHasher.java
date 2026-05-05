package com.sem3_5.elections.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class SecureHasher {

    private static final String SECRET_SALT = "HvA-HBO-ICT-2022";
    private static final String ALGORITHM = "SHA-512";

    public static String secureHash(String source) {
        if (source == null) return null;
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(String.format("%-16s", SECRET_SALT).getBytes(StandardCharsets.UTF_8));
            byte[] hashedResult = md.digest(source.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashedResult);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-512 algorithm not available", e);
        }
    }
}
