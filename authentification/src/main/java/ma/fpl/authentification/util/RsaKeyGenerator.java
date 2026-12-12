
package ma.fpl.authentification.util;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

import java.security.KeyPair;
import java.security.KeyPairGenerator;

import java.util.Base64;

public class RsaKeyGenerator {

    public static void main(String[] args) throws Exception {

        // Dossier où seront stockées les clés RSA
        Path certsDirectory = Path.of(
                "src", "main", "resources", "certs"
        );

        Files.createDirectories(certsDirectory);

        Path privateFile = certsDirectory.resolve("private.pem");
        Path publicFile = certsDirectory.resolve("public.pem");

        // Ne pas écraser une paire déjà générée
        if (Files.exists(privateFile) || Files.exists(publicFile)) {
            System.out.println(
                    "Attention : un fichier PEM existe déjà. "
                            + "Vérifie les clés avant de continuer."
            );
            return;
        }

        // Génération d'une paire RSA de 2048 bits
        KeyPairGenerator generator =
                KeyPairGenerator.getInstance("RSA");

        generator.initialize(2048);

        KeyPair keyPair = generator.generateKeyPair();

        // Enregistrement de la clé privée PKCS#8
        savePem(
                privateFile,
                "PRIVATE KEY",
                keyPair.getPrivate().getEncoded()
        );

        // Enregistrement de la clé publique X.509
        savePem(
                publicFile,
                "PUBLIC KEY",
                keyPair.getPublic().getEncoded()
        );

        System.out.println("Paire de clés RSA générée avec succès !");
        System.out.println("Clé privée : " + privateFile.toAbsolutePath());
        System.out.println("Clé publique : " + publicFile.toAbsolutePath());
    }

    private static void savePem(
            Path file,
            String type,
            byte[] encodedKey
    ) throws Exception {

        String base64 = Base64.getMimeEncoder(
                64,
                "\n".getBytes(StandardCharsets.US_ASCII)
        ).encodeToString(encodedKey);

        String pem =
                "-----BEGIN " + type + "-----\n"
                        + base64
                        + "\n-----END " + type + "-----\n";

        Files.writeString(
                file,
                pem,
                StandardCharsets.US_ASCII,
                StandardOpenOption.CREATE_NEW,
                StandardOpenOption.WRITE
        );
    }
}
