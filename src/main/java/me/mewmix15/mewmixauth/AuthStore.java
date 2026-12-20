package me.mewmix15.mewmixauth;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Properties;

public final class AuthStore {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static String salt = "";
    private static String hash = "";

    private AuthStore() {}

    public static synchronized void load() {
        Properties p = new Properties();
        try {
            if (Files.exists(MewMixAuth.AUTH_FILE)) {
                try (Reader r = Files.newBufferedReader(MewMixAuth.AUTH_FILE, StandardCharsets.UTF_8)) {
                    p.load(r);
                }
                salt = p.getProperty("salt", "");
                hash = p.getProperty("hash", "");
            } else {
                save();
                MewMixAuth.LOGGER.warn("MewMixAuth has no password yet. Stop the server and set one with the console command: mewmixauth setpassword YOUR_SECRET");
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not load MewMixAuth config", e);
        }
    }

    public static synchronized boolean isConfigured() {
        return !salt.isBlank() && !hash.isBlank();
    }

    public static synchronized boolean verify(String candidate) {
        if (!isConfigured()) return false;
        try {
            byte[] expected = Base64.getDecoder().decode(hash);
            byte[] actual = derive(candidate, Base64.getDecoder().decode(salt));
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            MewMixAuth.LOGGER.error("Password verification failed", e);
            return false;
        }
    }

    public static synchronized void setPassword(String password) throws Exception {
        byte[] saltBytes = new byte[16];
        RANDOM.nextBytes(saltBytes);
        salt = Base64.getEncoder().encodeToString(saltBytes);
        hash = Base64.getEncoder().encodeToString(derive(password, saltBytes));
        save();
    }

    private static byte[] derive(String password, byte[] saltBytes) throws Exception {
        javax.crypto.spec.PBEKeySpec spec = new javax.crypto.spec.PBEKeySpec(
                password.toCharArray(), saltBytes, 210_000, 256);
        try {
            return javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
                    .generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }

    private static synchronized void save() throws IOException {
        Properties p = new Properties();
        p.setProperty("salt", salt);
        p.setProperty("hash", hash);
        try (Writer w = Files.newBufferedWriter(MewMixAuth.AUTH_FILE, StandardCharsets.UTF_8)) {
            p.store(w, "MewMixAuth password hash; do not share this file");
        }
    }
}
