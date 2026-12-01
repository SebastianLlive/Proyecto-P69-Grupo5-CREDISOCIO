package modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Metodos para guardar las contrasenas de forma segura (hash SHA-256 con sal).
 * En el archivo se guarda "sal:hash".
 */
public class SeguridadUtil {

    private SeguridadUtil() {
    }

    private static String generarSal() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[8];
        random.nextBytes(bytes);
        return aHexadecimal(bytes);
    }

    private static String aHexadecimal(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    private static String calcularHash(String clave, String sal) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] resultado = digest.digest((sal + clave).getBytes(StandardCharsets.UTF_8));
            return aHexadecimal(resultado);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no esta disponible", e);
        }
    }

    /** Crea el texto "sal:hash" que se guarda en el archivo de usuarios. */
    public static String crearHash(String clave) {
        String sal = generarSal();
        return sal + ":" + calcularHash(clave, sal);
    }

    /** Compara la clave ingresada con el texto "sal:hash" guardado. */
    public static boolean verificar(String clave, String almacenado) {
        String[] partes = almacenado.split(":");
        if (partes.length != 2) {
            return false;
        }
        return calcularHash(clave, partes[0]).equals(partes[1]);
    }
}
