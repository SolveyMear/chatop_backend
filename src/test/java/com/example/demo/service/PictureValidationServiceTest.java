package com.example.demo.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import javax.imageio.ImageIO;

import org.springframework.mock.web.MockMultipartFile;

import com.example.demo.exception.InvalidPictureException;

import static org.junit.jupiter.api.Assertions.assertThrows;

public class PictureValidationServiceTest {

    private byte[] createImageBytes(String format, int width, int height)
        throws IOException {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        boolean written = ImageIO.write(image, format, output);

        if (!written) {
            throw new IllegalArgumentException("Unsupported image format: " + format);
        }

        return output.toByteArray();
    }

    @Test
    void shouldReturnJpgWhenPictureIsValidJpeg() throws IOException {
        // Arrange : préparer une image JPEG
        byte[] imageBytes = createImageBytes("JPEG", 100, 100);

        MockMultipartFile picture = new MockMultipartFile("picture", "photo.jpg", "image/jpeg", imageBytes);

        PictureValidationService service = new PictureValidationService();

        // Act : appeler verifyImageAndGetExtension()
        String extension = service.verifyImageAndGetExtension(picture);

        // Assert : vérifier que le résultat est ".jpg"
        assertEquals(".jpg", extension);
    }

    @Test
    void shouldReturnPngWhenPictureIsValidPng() throws IOException {
        // Arrange : préparer une image JPEG
        byte[] imageBytes = createImageBytes("PNG", 100, 100);

        MockMultipartFile picture = new MockMultipartFile("picture", "photo.png", "image/png", imageBytes);

        PictureValidationService service = new PictureValidationService();

        // Act : appeler verifyImageAndGetExtension()
        String extension = service.verifyImageAndGetExtension(picture);

        // Assert : vérifier que le résultat est ".jpg"
        assertEquals(".png", extension);
    }

    @Test
    void shouldThrowExceptionWhenPictureIsNull() {

        //Arrange
        PictureValidationService service = new PictureValidationService();

        //Act & Assert
        assertThrows(InvalidPictureException.class,
            () -> service.verifyImageAndGetExtension(null)
        );
    }

    @Test
    void shouldThrowExceptionWhenPictureIsEmpty() {

        MockMultipartFile picture = new MockMultipartFile("picture", "empty.png", "image/png", new byte[0]);

        PictureValidationService service = new PictureValidationService();

        assertThrows(
            InvalidPictureException.class,
            () -> service.verifyImageAndGetExtension(picture)
        );
    }

    @Test
    void shouldThrowExceptionWhenFileIsNotAnImage() {
        byte[] textBytes = "This is not an image".getBytes();

        MockMultipartFile picture = new MockMultipartFile("picture", "fake-image.png", "image.png", textBytes);

        PictureValidationService service = new PictureValidationService();

        assertThrows(
            InvalidPictureException.class,
            () -> service.verifyImageAndGetExtension(picture)
        );
    }

    @Test
    void shouldThrowExceptionWhenImageFormatIsNotAllowed() throws IOException {

        // Arrange
        byte[] imageBytes = createImageBytes("GIF", 100, 100);

        MockMultipartFile picture = new MockMultipartFile(
            "picture",
            "photo.gif",
            "image/gif",
            imageBytes
        );

        PictureValidationService service = new PictureValidationService();

        // Act & Assert
        assertThrows(
            InvalidPictureException.class,
            () -> service.verifyImageAndGetExtension(picture)
        );
    }
    @Test
    void shouldThrowExceptionWhenImageIsTooWide() throws IOException {

        // Arrange
        byte[] imageBytes = createImageBytes("PNG", 4001, 100);

        MockMultipartFile picture = new MockMultipartFile(
            "picture",
            "too-wide.png",
            "image/png",
            imageBytes
        );

        PictureValidationService service = new PictureValidationService();

        // Act & Assert
        assertThrows(
            InvalidPictureException.class,
            () -> service.verifyImageAndGetExtension(picture)
        );
    }

    @Test
    void shouldThrowExceptionWhenImageIsTooHigh() throws IOException {

        // Arrange
        byte[] imageBytes = createImageBytes("PNG", 100, 4001);

        MockMultipartFile picture = new MockMultipartFile(
                "picture",
                "too-high.png",
                "image/png",
                imageBytes
        );

        PictureValidationService service = new PictureValidationService();

        // Act & Assert
        assertThrows(
                InvalidPictureException.class,
                () -> service.verifyImageAndGetExtension(picture)
        );
    }
}
