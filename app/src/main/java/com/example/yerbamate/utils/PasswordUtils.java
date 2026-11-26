package com.example.yerbamate.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;


public final class PasswordUtils {


    private static final int ITERACIONES = 10_000;
    private static final int LARGO_SALT_BYTES = 16;
    private static final int LARGO_HASH_BITS = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private static final String SEPARADOR = ":";


    private PasswordUtils() {
    }


    public static String hashear(String contrasena) {
        byte[] salt = new byte[LARGO_SALT_BYTES];
        new SecureRandom().nextBytes(salt);

        byte[] hash = calcularHash(contrasena, salt, ITERACIONES);

        return ITERACIONES + SEPARADOR
                + Base64.getEncoder().encodeToString(salt) + SEPARADOR
                + Base64.getEncoder().encodeToString(hash);
    }


    public static boolean verificar(String contrasena, String guardado) {
        if (contrasena == null || guardado == null) {
            return false;
        }

        String[] partes = guardado.split(SEPARADOR);
        if (partes.length != 3) {
            return false;
        }

        try {
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] salt = Base64.getDecoder().decode(partes[1]);
            byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);

            byte[] hashCalculado = calcularHash(contrasena, salt, iteraciones);


            return MessageDigest.isEqual(hashEsperado, hashCalculado);
        } catch (IllegalArgumentException e) {

            return false;
        }
    }

    private static byte[] calcularHash(String contrasena, byte[] salt, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(contrasena.toCharArray(), salt, iteraciones, LARGO_HASH_BITS);
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance(ALGORITMO);
            return fabrica.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {

            throw new IllegalStateException("error de hash", e);
        }
    }
}