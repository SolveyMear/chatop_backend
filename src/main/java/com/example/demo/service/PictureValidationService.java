
package com.example.demo.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.exception.InvalidPictureException;

@Service
public class PictureValidationService {

    private static final int MAX_WIDTH = 4000;
    private static final int MAX_HEIGHT = 4000;

    public String verifyImageAndGetExtension(MultipartFile picture) {

        // Vérifier que le fichier existe et n'est pas vide
        if (picture == null || picture.isEmpty()) {
            throw new InvalidPictureException("Picture file is required");
        }

        try (InputStream inputStream = picture.getInputStream();
             ImageInputStream imageInput =
                     ImageIO.createImageInputStream(inputStream)) {

            // Vérifier que Java arrive à lire le fichier comme une image
            if (imageInput == null) {
                throw new InvalidPictureException(
                    "The uploaded file is not a readable image"
                );
            }

            // Rechercher un lecteur capable de reconnaître le contenu
            Iterator<ImageReader> readers =
                    ImageIO.getImageReaders(imageInput);

            if (!readers.hasNext()) {
                throw new InvalidPictureException(
                    "The uploaded file is not a supported image"
                );
            }

            ImageReader reader = readers.next();

            try {
                reader.setInput(imageInput, true, true);

                // Vérifier le format réel
                String format = reader.getFormatName();

                String extension;

                if (format.equalsIgnoreCase("JPEG")) {
                    extension = ".jpg";
                } else if (format.equalsIgnoreCase("PNG")) {
                    extension = ".png";
                } else {
                    throw new InvalidPictureException(
                        "Only JPEG and PNG images are allowed"
                    );
                }

                // Vérifier les dimensions
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);

                if (width <= 0 || height <= 0
                        || width > MAX_WIDTH
                        || height > MAX_HEIGHT) {

                    throw new InvalidPictureException(
                        "The image dimensions are too large"
                    );
                }

                return extension;

            } finally {
                // Libérer les ressources du lecteur
                reader.dispose();
            }

        } catch (IOException e) {
            throw new InvalidPictureException(
                "The uploaded image could not be read"
            );
        }
    }
}
