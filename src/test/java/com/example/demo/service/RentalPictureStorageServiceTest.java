package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import com.example.demo.exception.InvalidPictureException;
import com.example.demo.exception.PictureStorageException;

public class RentalPictureStorageServiceTest {
    
    @TempDir
    Path temporaryDirectory;

    private static final String UPLOAD_URL_PREFIX = "/api/uploads";

    @Test
    void storeWritesPictureAndReturnsItsUrl() throws IOException {
        PictureValidationService validationService = mock(PictureValidationService.class);
        byte[] content = {1, 2, 3, 4};

        MockMultipartFile picture = new MockMultipartFile("picture", "photo.png", "image.png", content);

        when(validationService.verifyImageAndGetExtension(picture))
            .thenReturn(".png");

        Path uploadDirectory = temporaryDirectory.resolve("uploads");
        RentalPictureStorageService storageService = new RentalPictureStorageService(
                uploadDirectory.toString(), UPLOAD_URL_PREFIX, validationService);

        String pictureUrl = storageService.store(picture);
        String fileUrlPrefix = UPLOAD_URL_PREFIX + "/";
        assertTrue(pictureUrl.startsWith(fileUrlPrefix));

        String filename = pictureUrl.substring(fileUrlPrefix.length());
        assertTrue(filename.endsWith(".png"));

        assertTrue(Files.isDirectory(uploadDirectory));
        Path savedFile = uploadDirectory.resolve(filename);
        assertTrue(Files.exists(savedFile));
        assertArrayEquals(content, Files.readAllBytes(savedFile));

        verify(validationService).verifyImageAndGetExtension(picture);
    }

    @Test
    void storeDoesNotCreateDirectoryWhenPictureValidationFails() {
        PictureValidationService validationService = mock(PictureValidationService.class);
        MockMultipartFile picture = new MockMultipartFile(
                "picture", "invalid.png", "image/png", new byte[] { 1 });
        Path uploadDirectory = temporaryDirectory.resolve("uploads");
        when(validationService.verifyImageAndGetExtension(picture))
                .thenThrow(new InvalidPictureException("Invalid picture"));

        RentalPictureStorageService storageService = new RentalPictureStorageService(
                uploadDirectory.toString(), UPLOAD_URL_PREFIX, validationService);

        assertThrows(InvalidPictureException.class, () -> storageService.store(picture));

        assertFalse(Files.exists(uploadDirectory));
    }

    @Test
    void storeWrapsFileSystemErrorsInPictureStorageException() throws IOException {
        PictureValidationService validationService = mock(PictureValidationService.class);
        MockMultipartFile picture = new MockMultipartFile(
                "picture", "photo.png", "image/png", new byte[] { 1, 2, 3 });
        Path pathOccupiedByFile = temporaryDirectory.resolve("not-a-directory");
        Files.write(pathOccupiedByFile, new byte[] { 1 });
        when(validationService.verifyImageAndGetExtension(picture))
                .thenReturn(".png");

        RentalPictureStorageService storageService = new RentalPictureStorageService(
                pathOccupiedByFile.toString(), UPLOAD_URL_PREFIX, validationService);

        PictureStorageException exception = assertThrows(
                PictureStorageException.class,
                () -> storageService.store(picture));

        assertInstanceOf(IOException.class, exception.getCause());
    }
}

