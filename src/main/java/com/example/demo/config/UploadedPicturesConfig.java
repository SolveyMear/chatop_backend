package com.example.demo.config;

import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer; // permet de personnaliser la configuration de Spring MVC

// Indique à Spring où trouver les images démandées par le navigateur
// Spring appelle automatiquement cette méthode au démarrage de l'application pour enregistrer les correspondances entre les URL et les ressources physiques.

@Configuration
public class UploadedPicturesConfig implements WebMvcConfigurer{
    
    private final Path uploadDirectory;
    private final String uploadUrlPrefix;

    public UploadedPicturesConfig(
        @Value("${app.upload-dir}") String uploadDirectory,
        @Value("${app.upload-url-prefix}") String uploadUrlPrefix) {
            this.uploadDirectory = Path.of(uploadDirectory)
                .toAbsolutePath()
                .normalize();
            this.uploadUrlPrefix = uploadUrlPrefix;
    }


    //Cette méthode déclare des correspondances entre des emplacements physiques et les URL
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String location = uploadDirectory.toUri().toString();
        if (!location.endsWith("/")) {
            location += "/";
        }

        registry.addResourceHandler(uploadUrlPrefix + "/**")
                .addResourceLocations(location);
    }
}
