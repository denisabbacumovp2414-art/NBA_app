package com.example.nba_teamsshou.ui;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Region;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Загружает декоративное фото Kobe Bryant для экранов команд и игроков.
 */
public final class KobePhotoSupport {
    private static final String RESOURCE_DIRECTORY = "/com/example/nba_teamsshou/images/";
    private static final String BASE_FILE_NAME = "kobe-bryant";
    private static final String[] SUPPORTED_EXTENSIONS = {"jpg", "png", "jpeg"};
    private static final List<Path> FILE_DIRECTORIES = List.of(
            Path.of("src", "main", "resources", "com", "example", "nba_teamsshou", "images"),
            Path.of("target", "classes", "com", "example", "nba_teamsshou", "images")
    );

    private KobePhotoSupport() {
    }

    // Показывает панель с фото только если изображение реально найдено.
    public static void applyPhoto(ImageView imageView, Region photoPane) {
        if (imageView == null || photoPane == null) {
            return;
        }

        Image image = loadPhoto();
        boolean hasImage = image != null;
        imageView.setImage(image);
        imageView.setVisible(hasImage);
        imageView.setManaged(hasImage);
        photoPane.setVisible(hasImage);
        photoPane.setManaged(hasImage);
    }

    // Сначала ищет файл в проекте/target, затем пробует ресурс из classpath.
    private static Image loadPhoto() {
        for (Path directory : FILE_DIRECTORIES) {
            for (String extension : SUPPORTED_EXTENSIONS) {
                Path path = directory.resolve(BASE_FILE_NAME + "." + extension);
                if (!Files.isRegularFile(path)) {
                    continue;
                }

                Image image = createImage(path.toUri().toString());
                if (image != null) {
                    return image;
                }
            }
        }

        for (String extension : SUPPORTED_EXTENSIONS) {
            URL resource = KobePhotoSupport.class.getResource(RESOURCE_DIRECTORY + BASE_FILE_NAME + "." + extension);
            if (resource == null) {
                continue;
            }

            Image image = createImage(resource.toExternalForm());
            if (image != null) {
                return image;
            }
        }
        return null;
    }

    private static Image createImage(String url) {
        Image image = new Image(url, 900, 900, true, true, false);
        return image.isError() ? null : image;
    }
}
