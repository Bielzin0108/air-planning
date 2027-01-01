package br.com.airplanning.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

public class Criptografia {

    private static final int ITERACOES = 210_000;
    private static final int TAMANHO_BITS = 256;

    private Criptografia() {
    }

    // Gera um hash PBKDF2 com salt aleatório, no formato "iteracoes:salt:hash"
    public static String gerarHash(String senha) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder base64 = Base64.getEncoder();
        return ITERACOES + ":" + base64.encodeToString(salt) + ":"
                + base64.encodeToString(pbkdf2(senha, salt, ITERACOES));
    }

    // Compara a senha informada com o hash salvo no banco
    public static boolean conferir(String senha, String hashSalvo) {
        if (senha == null || hashSalvo == null) {
            return false;
        }
        String[] partes = hashSalvo.split(":");
        if (partes.length != 3) {
            return false;
        }
        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] esperado = Base64.getDecoder().decode(partes[2]);
        return MessageDigest.isEqual(esperado, pbkdf2(senha, salt, Integer.parseInt(partes[0])));
    }

    private static byte[] pbkdf2(String senha, byte[] salt, int iteracoes) {
        try {
            PBEKeySpec spec = new PBEKeySpec(senha.toCharArray(), salt, iteracoes, TAMANHO_BITS);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }
}
