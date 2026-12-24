package com.bioskop.bioskop_app.util;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class PasswordUtil {
    private static final int ITERASI = 120_000;
    private PasswordUtil() { }

    public static String hash(String password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder b = Base64.getEncoder();
        return "pbkdf2$" + ITERASI + "$" + b.encodeToString(salt) + "$" + b.encodeToString(derive(password, salt, ITERASI));
    }
    public static boolean verify(String password, String stored) {
        String[] p = stored.split("\\$");
        if (p.length != 4) return false;
        Base64.Decoder b = Base64.getDecoder();
        return MessageDigest.isEqual(b.decode(p[3]), derive(password, b.decode(p[2]), Integer.parseInt(p[1])));
    }
    private static byte[] derive(String password, byte[] salt, int iterasi) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterasi, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
