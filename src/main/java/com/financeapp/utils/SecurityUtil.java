package com.financeapp.utils;

import at.favre.lib.crypto.bcrypt.BCrypt;

public class SecurityUtil {
    private static final int BCRYPT_COST = 12;
    private static final BCrypt.Hasher hasher = BCrypt.withDefaults();
    private static final BCrypt.Verifyer verifier = BCrypt.verifyer();

    public static String hashPassword(String password) {
        ValidationUtil.validateNotNull(password, "Password cannot be null");
        return hasher.hashToString(BCRYPT_COST, password.toCharArray());
    }

    public static boolean verifyPassword(String password, String hash) {
        ValidationUtil.validateNotNull(password, "Password cannot be null");
        ValidationUtil.validateNotNull(hash, "Hashed password cannot be null");

        return verifier.verify(password.toCharArray(), hash).verified;
    }

    public static String generateSecureToken() {
        byte[] randomBytes = new byte[32];
        java.security.SecureRandom secureRandom = new java.security.SecureRandom();
        secureRandom.nextBytes(randomBytes);
        return java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }
}