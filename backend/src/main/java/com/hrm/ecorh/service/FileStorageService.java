package com.hrm.ecorh.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import com.hrm.ecorh.exception.BadRequestException;

import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

/**
 * Service de gestion du stockage des photos d'employés.
 * Valide le type MIME, génère un nom unique et persiste sur disque.
 */
@Slf4j
@Service
public class FileStorageService {

    private static final List<String> ALLOWED_TYPES =
            List.of("image/jpeg", "image/jpg", "image/png", "image/webp");
    private static final long MAX_SIZE_BYTES = 5 * 1024 * 1024L; // 5 Mo

    private final Path uploadDir;

    public FileStorageService(@Value("${app.file-storage.upload-dir}") String uploadDirPath) {
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
            log.info("Répertoire d'upload initialisé : {}", this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("Impossible de créer le répertoire d'upload", e);
        }
    }

    /**
     * Stocke une photo et retourne le nom de fichier généré.
     *
     * @param file    fichier reçu
     * @param prefix  préfixe du nom de fichier (ex : matricule de l'employé)
     * @return        nom du fichier stocké (ex : "EMP001_uuid.jpg")
     */
    public String storePhoto(MultipartFile file, String prefix) {
        validateFile(file);

        String originalName = StringUtils.cleanPath(
                file.getOriginalFilename() != null ? file.getOriginalFilename() : "photo");
        String extension    = getExtension(originalName);
        String fileName     = prefix + "_" + UUID.randomUUID() + "." + extension;

        try {
            Path targetPath = this.uploadDir.resolve(fileName);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Photo stockée : {}", fileName);
            return fileName;
        } catch (IOException ex) {
            throw new RuntimeException("Impossible de stocker le fichier " + fileName, ex);
        }
    }

    /**
     * Supprime une photo existante par son nom de fichier.
     */
    public void deletePhoto(String fileName) {
        if (fileName == null || fileName.isBlank()) return;
        try {
            Path filePath = this.uploadDir.resolve(fileName).normalize();
            Files.deleteIfExists(filePath);
            log.info("Photo supprimée : {}", fileName);
        } catch (IOException ex) {
            log.warn("Impossible de supprimer la photo '{}': {}", fileName, ex.getMessage());
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Le fichier est vide");
        }
        if (file.getSize() > MAX_SIZE_BYTES) {
            throw new BadRequestException("La photo dépasse la taille maximale autorisée (5 Mo)");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException(
                "Type de fichier non autorisé. Types acceptés : JPEG, PNG, WEBP");
        }
    }

    private String getExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return (lastDot > 0) ? fileName.substring(lastDot + 1).toLowerCase() : "jpg";
    }

}
