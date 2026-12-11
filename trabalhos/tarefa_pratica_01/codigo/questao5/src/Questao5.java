import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.Scanner;
import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.codec.binary.Hex;

/*
Crie um programa que recebe uma string pelo teclado e cifra a string usando CRIPTOGRAFIA
AUTENTICADA (AES no modo GCM). O programa também deve gerar uma boa chave usando PBKDF2.
 */
public class Questao5 {

    private static final int ITERACOES = 210000;   // recomendação OWASP para PBKDF2-HMAC-SHA512
    private static final int TAMANHO_CHAVE = 128;  // bits
    private static final int TAMANHO_IV = 12;      // bytes, recomendado para GCM
    private static final int TAMANHO_TAG = 128;    // bits

    private final SecureRandom random = new SecureRandom();

    public SecretKey geraChave(char[] senha, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(senha, salt, ITERACOES, TAMANHO_CHAVE);
        SecretKeyFactory pbkdf2 = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA512");
        byte[] chave = pbkdf2.generateSecret(spec).getEncoded();
        spec.clearPassword();
        return new SecretKeySpec(chave, "AES");
    }

    public byte[] geraBytes(int tamanho) {
        byte[] bytes = new byte[tamanho];
        random.nextBytes(bytes);
        return bytes;
    }

    public byte[] encrypt(String strToEncrypt, SecretKey chave, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG, iv));
        return cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8));
    }

    public String decrypt(byte[] cifrado, SecretKey chave, byte[] iv) throws GeneralSecurityException {
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        cipher.init(Cipher.DECRYPT_MODE, chave, new GCMParameterSpec(TAMANHO_TAG, iv));
        return new String(cipher.doFinal(cifrado), StandardCharsets.UTF_8);
    }

    public static void main(String args[]) throws GeneralSecurityException {
        Questao5 obj = new Questao5();
        Scanner input = new Scanner(System.in);

        System.out.println("Digite a senha: ");
        char[] senha = input.nextLine().toCharArray();
        System.out.println("Digite a msg para cifrar: ");
        String paraCifrar = input.nextLine();

        byte[] salt = obj.geraBytes(16);
        SecretKey chave = obj.geraChave(senha, salt);
        java.util.Arrays.fill(senha, '\0');
        byte[] iv = obj.geraBytes(TAMANHO_IV);

        System.out.println("Salt \t= " + Hex.encodeHexString(salt));
        System.out.println("Chave (PBKDF2) \t= " + Hex.encodeHexString(chave.getEncoded()));
        System.out.println("IV \t= " + Hex.encodeHexString(iv));

        System.out.println("Mensagem original = " + paraCifrar);
        byte[] cifrada = obj.encrypt(paraCifrar, chave, iv);
        System.out.println("Mensagem cifrada (texto cifrado + tag) = " + Hex.encodeHexString(cifrada));
        System.out.println("Mensagem decifrada = " + obj.decrypt(cifrada, chave, iv));
    }
}
