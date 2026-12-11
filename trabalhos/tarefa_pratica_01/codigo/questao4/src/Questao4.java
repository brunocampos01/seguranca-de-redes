/*
Crie um programa que recebe duas strings pelo teclado, calcula o hash (resumo criptográfico) e o MAC
de cada uma das strings escrevendo o resultado na tela. Teste e explique o funcionamento do
programa com entrada de strings iguais e depois com entrada de strings diferentes.
 */

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.Scanner;

import javax.crypto.*;


public class Questao4
{
    // A mesma chave HMAC é usada para as duas mensagens; assim, strings iguais
    // geram MACs iguais e strings diferentes geram MACs diferentes.
    private final SecretKey hMacKey;

    public Questao4() throws NoSuchAlgorithmException {
        KeyGenerator generator = KeyGenerator.getInstance("HmacSHA256");
        hMacKey = generator.generateKey();
    }

    public void calculaHash(String input) throws NoSuchAlgorithmException {
        MessageDigest hash = MessageDigest.getInstance("SHA-256");

        System.out.println("Texto original : " + input);

        byte[] messageHash = hash.digest(input.getBytes(StandardCharsets.UTF_8));

        System.out.println("Hash: " + Utils.toHex(messageHash));
        System.out.println("Tamanho do hash em bytes: " + hash.getDigestLength());
    }

    public void calculaMAC(String input) throws NoSuchAlgorithmException, InvalidKeyException {
        Mac hMac = Mac.getInstance("HmacSHA256");

        System.out.println("Texto original : " + input);

        hMac.init(hMacKey);
        byte[] messageMac = hMac.doFinal(input.getBytes(StandardCharsets.UTF_8));

        System.out.println("Mac: " + Utils.toHex(messageMac));
    }

    public static void main(String[] args) throws Exception
    {
        Questao4 obj = new Questao4();
        String msg;

        Scanner input = new Scanner(System.in);
        System.out.println("Digite a primeira msg: ");
        msg = input.nextLine();

        obj.calculaHash(msg);
        obj.calculaMAC(msg);


        System.out.println("Digite a segunda msg: ");
        msg = input.nextLine();

        obj.calculaHash(msg);
        obj.calculaMAC(msg);

    }
}
