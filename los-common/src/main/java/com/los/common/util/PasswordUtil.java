package com.los.common.util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Centralized password hashing utility.
 * Never store or compare plain-text passwords anywhere in the app.
 */
public class PasswordUtil {

    private PasswordUtil() {
        // utility class
    }

    public static String hash(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));
    }

    public static boolean verify(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }
}
