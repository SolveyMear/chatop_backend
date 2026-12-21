package com.example.demo.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import com.example.demo.exception.PictureStorageException;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

// Vérifie et enregistre physiquement l'image, puis retourne l'URL de l'image stockée.

@Service
public class RentalPictureStorageService {

    private final PictureValidationService pictureValidationService;
    private final Path uploadDirectory;
    private final String uploadUrlPrefix;

    public RentalPictureStorageService(
        @Value("${app.upload-dir}") String uploadDirectory,
        @Value("${app.upload-url-prefix}") String uploadUrlPrefix,
        PictureValidationService pictureValidationService) {
            this.uploadDirectory = Path.of(uploadDirectory)
            .toAbsolutePath()
            .normalize();
            this.uploadUrlPrefix = uploadUrlPrefix;
            this.pictureValidationService = pictureValidationService;;
    }

    public String store(MultipartFile picture) {

        // Vérifier le fichier et récupérer l'extension
        String extension = pictureValidationService.verifyImageAndGetExtension(picture);

        // Renommer le fichier avec un nom unique pour éviter les collisions
        String filename = UUID.randomUUID() + extension;
        Path destination = uploadDirectory.resolve(filename);

        // Créer un dossier s'il n'existe pas encore et y enregistrer le fichier
        // Try-with-resources ferme le flux d'entrée automatiquement après la copie
        try {
            Files.createDirectories(uploadDirectory);

            try (InputStream input = picture.getInputStream()) {  // lire le flux d'entrée du fichier
                Files.copy(input, destination);  // copier le flux d'entrée dans le dossier de destination
            }
        } catch (IOException e) {
            throw new PictureStorageException("Could not store the picture", e);
        }
        // Retourner l'URL de l'image stockée
        return uploadUrlPrefix + "/" + filename;
    }
}
