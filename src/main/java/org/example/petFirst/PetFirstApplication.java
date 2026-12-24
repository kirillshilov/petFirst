package org.example.petFirst;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

@SpringBootApplication
public class PetFirstApplication {

    public static void main(String[] args) throws NoSuchAlgorithmException, IOException {
        ensureJwtKeysExist();
        SpringApplication.run(PetFirstApplication.class, args);
    }

    private static void ensureJwtKeysExist() throws NoSuchAlgorithmException, IOException {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        String privateKey = """
                -----BEGIN PRIVATE KEY-----
                """ + Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPrivate().getEncoded())
                + "\n-----END PRIVATE KEY-----\n";

        String publicKey = """
                -----BEGIN PUBLIC KEY-----
                """ + Base64.getMimeEncoder(64, new byte[]{'\n'})
                .encodeToString(keyPair.getPublic().getEncoded())
                + "\n-----END PUBLIC KEY-----\n";
        boolean privateKeyExists = Files.exists(Path.of("private.pem"));
        boolean publicKeyExists = Files.exists(Path.of("public.pem"));
        if (!privateKeyExists && !publicKeyExists) {
            Files.writeString(Path.of("private.pem"), privateKey);
            Files.writeString(Path.of("public.pem"), publicKey);
            System.out.println("RSA-ключи успешно созданы!");
        } else if (privateKeyExists != publicKeyExists) {
            throw new IllegalStateException("Для JWT должны быть доступны оба файла: private.pem и public.pem");
        }
    }
}
