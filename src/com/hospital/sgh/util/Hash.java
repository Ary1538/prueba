package com.hospital.sgh.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utilidades de seguridad para el almacenamiento de contraseñas.
 * <p>
 * Se usa PBKDF2 con HMAC-SHA256, sal aleatoria por usuario e iteraciones
 * configurables. El valor almacenado tiene el formato
 * {@code iteraciones:salBase64:hashBase64}.
 *
 * @author Equipo SGH
 */
public final class Hash {

    private static final int ITERACIONES = 120_000;
    private static final int BITS = 256;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Hash() {
    }

    public static String crear(String clave) {
        if (clave == null || clave.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        byte[] sal = new byte[16];
        ALEATORIO.nextBytes(sal);
        byte[] hash = pbkdf2(clave.toCharArray(), sal, ITERACIONES, BITS);
        Base64.Encoder codificador = Base64.getEncoder();
        return ITERACIONES + ":" + codificador.encodeToString(sal) + ":" + codificador.encodeToString(hash);
    }

    public static boolean verificar(String clave, String almacenado) {
        if (clave == null || almacenado == null) {
            return false;
        }
        String[] partes = almacenado.split(":");
        if (partes.length != 3) {
            return false;
        }
        try {
            int iteraciones = Integer.parseInt(partes[0]);
            byte[] sal = Base64.getDecoder().decode(partes[1]);
            byte[] esperado = Base64.getDecoder().decode(partes[2]);
            byte[] calculado = pbkdf2(clave.toCharArray(), sal, iteraciones, esperado.length * 8);
            return MessageDigest.isEqual(esperado, calculado);
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] clave, byte[] sal, int iteraciones, int bits) {
        try {
            PBEKeySpec spec = new PBEKeySpec(clave, sal, iteraciones, bits);
            SecretKeyFactory fabrica = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return fabrica.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException ex) {
            throw new IllegalStateException("No fue posible calcular el hash de la contraseña.", ex);
        }
    }
}
