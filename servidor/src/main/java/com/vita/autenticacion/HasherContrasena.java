package com.vita.autenticacion;

import org.springframework.stereotype.Component;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

/** Hash de contraseñas con PBKDF2 (JDK, sin dependencias). Formato: iteraciones:sal:hash. */
@Component
public class HasherContrasena {

    private static final int ITERATIONS = 120_000;
    private static final int KEY_BITS = 256;
    private static final int SALT_BYTES = 16;

    public String hash(String contrasena) {
        try {
            byte[] salt = new byte[SALT_BYTES];
            new SecureRandom().nextBytes(salt);
            byte[] key = derive(contrasena.toCharArray(), salt, ITERATIONS);
            Base64.Encoder enc = Base64.getEncoder();
            return ITERATIONS + ":" + enc.encodeToString(salt) + ":" + enc.encodeToString(key);
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo cifrar la contraseña", e);
        }
    }

    public boolean matches(String contrasena, String stored) {
        try {
            String[] parts = stored.split(":");
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(contrasena.toCharArray(), salt, iterations);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private byte[] derive(char[] contrasena, byte[] salt, int iterations) throws Exception {
        KeySpec spec = new PBEKeySpec(contrasena, salt, iterations, KEY_BITS);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }
}
