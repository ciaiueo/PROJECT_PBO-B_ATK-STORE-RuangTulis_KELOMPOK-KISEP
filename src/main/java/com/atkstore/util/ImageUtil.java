package com.atkstore.util;

import com.atkstore.database.DatabaseConfig;
import javafx.scene.image.Image;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Utilitas untuk memuat dan menyimpan gambar barang serta bukti transfer.
 */
public final class ImageUtil {

    private ImageUtil() {
    }

    public static Image loadImage(String pathOrFileName) {
        if (pathOrFileName == null || pathOrFileName.isBlank()) {
            return null;
        }
        String cleaned = pathOrFileName.trim();

        // 1. Cek sebagai path file langsung (relatif terhadap working dir atau absolut)
        Image image = loadFromFile(new File(cleaned));
        if (image != null) {
            return image;
        }

        // 2. Cek di folder uploads/barang
        image = loadFromFile(new File(DatabaseConfig.PRODUCT_IMAGE_DIR, cleaned));
        if (image != null) {
            return image;
        }

        // 3. Cek di folder uploads/bukti_transfer
        image = loadFromFile(new File(DatabaseConfig.UPLOAD_DIR, cleaned));
        if (image != null) {
            return image;
        }

        // 4. Cek di classpath resources (/images/ dan /com/atkstore/images/)
        String resourcePath = cleaned.replace('\\', '/');
        String resourceName = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        if (resourceName.startsWith("images/")) {
            resourceName = resourceName.substring("images/".length());
        }

        String[] resourceCandidates = {
            "/images/" + resourceName,
            "/com/atkstore/images/" + resourceName,
            resourcePath.startsWith("/") ? resourcePath : "/" + resourcePath
        };
        for (String candidate : resourceCandidates) {
            URL resource = ImageUtil.class.getResource(candidate);
            if (resource != null) {
                image = loadFromUri(resource.toExternalForm());
                if (image != null) {
                    return image;
                }
            }
        }

        // 5. Fallback ke folder images/ di root project dan src/main/resources/images/
        image = loadFromFile(new File("images", resourceName));
        if (image != null) {
            return image;
        }
        return loadFromFile(new File("src/main/resources/images", resourceName));
    }

    private static Image loadFromFile(File file) {
        if (file.exists() && file.isFile()) {
            return loadFromUri(file.toURI().toString());
        }
        return null;
    }

    private static Image loadFromUri(String uri) {
        Image image = new Image(uri, false);
        return image.isError() ? null : image;
    }

    public static String copyToDirectory(File sourceFile, String targetDir) throws IOException {
        Path dirPath = Paths.get(targetDir);
        Files.createDirectories(dirPath);
        String uniqueName = System.currentTimeMillis() + "_" + sourceFile.getName().replaceAll("\\s+", "_");
        Path targetPath = dirPath.resolve(uniqueName);
        Files.copy(sourceFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
        return targetDir + "/" + uniqueName;
    }
}
