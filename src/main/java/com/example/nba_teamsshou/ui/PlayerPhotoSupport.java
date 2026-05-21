package com.example.nba_teamsshou.ui;

import com.example.nba_teamsshou.models.PlayerCareerStats;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * UI-хелпер фотографий игроков: загрузка, fallback-инициалы, выбор и сохранение файла.
 */
public final class PlayerPhotoSupport {
    // Фото ищутся в ресурсах проекта, собранном target и пользовательской папке.
    private static final String PHOTO_ROOT = "/com/example/nba_teamsshou/images/players/";
    private static final String[] SUPPORTED_EXTENSIONS = {"png", "jpg", "jpeg", "gif"};
    private static final List<Path> PHOTO_DIRECTORIES = List.of(
            Path.of("src", "main", "resources", "com", "example", "nba_teamsshou", "images", "players"),
            Path.of("target", "classes", "com", "example", "nba_teamsshou", "images", "players"),
            Path.of(System.getProperty("user.home"), ".nba_teamsshou", "images", "players")
    );

    private PlayerPhotoSupport() {
    }

    // Создает мини-фото для таблиц игроков и отчетов.
    public static StackPane createCompactPhoto(PlayerCareerStats player) {
        StackPane frame = new StackPane();
        frame.getStyleClass().add("playerListPhotoFrame");
        frame.setAlignment(Pos.CENTER);
        frame.setMinSize(62, 62);
        frame.setPrefSize(62, 62);
        frame.setMaxSize(62, 62);

        Image image = loadPhoto(player);
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(56);
            imageView.setFitHeight(56);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.getStyleClass().add("playerListPhotoImage");
            frame.getChildren().add(imageView);
        } else {
            frame.getChildren().add(createFallbackBadge(player, "playerListPhotoFallback", "playerListPhotoInitials", "playerListPhotoMeta"));
        }
        return frame;
    }

    // Заполняет крупное фото на детальном экране игрока.
    public static void applyLargePhoto(
            PlayerCareerStats player,
            ImageView imageView,
            StackPane fallbackPane,
            Label initialsLabel,
            Label metaLabel
    ) {
        Image image = loadPhoto(player);
        boolean hasImage = image != null;

        imageView.setImage(image);
        imageView.setVisible(hasImage);
        imageView.setManaged(hasImage);
        fallbackPane.setVisible(!hasImage);
        fallbackPane.setManaged(!hasImage);

        if (!hasImage) {
            initialsLabel.setText(buildInitials(player));
            metaLabel.setText(valueOrDash(player.getPosition()).toUpperCase(Locale.ROOT));
        }
    }

    // Ищет фото по id игрока, затем по slug имени.
    public static Image loadPhoto(PlayerCareerStats player) {
        Image image = findImage(String.valueOf(player.getPlayerId()));
        if (image != null) {
            return image;
        }
        return findImage(slugify(player.getNamePlayers()));
    }

    // Настраивает выбор только поддерживаемых форматов изображений.
    public static FileChooser createPhotoFileChooser() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Выберите фото игрока");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Изображения",
                "*.png",
                "*.jpg",
                "*.jpeg",
                "*.gif"
        ));
        return fileChooser;
    }

    // Сохраняет фото под id и slug-именем во все рабочие папки изображений.
    public static void savePhoto(File sourceFile, int playerId, String playerName) throws IOException {
        if (sourceFile == null) {
            return;
        }

        Path sourcePath = sourceFile.toPath().toAbsolutePath().normalize();
        if (!Files.isRegularFile(sourcePath)) {
            throw new IOException("Selected photo file does not exist.");
        }

        String extension = extensionFor(sourceFile);
        String idBaseName = String.valueOf(playerId);
        String slugBaseName = slugify(playerName);
        byte[] imageBytes = Files.readAllBytes(sourcePath);

        IOException failure = null;
        boolean saved = false;
        for (Path directory : PHOTO_DIRECTORIES) {
            try {
                Files.createDirectories(directory);
                deleteExistingImages(directory, idBaseName);
                Files.write(
                        directory.resolve(idBaseName + "." + extension),
                        imageBytes,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING,
                        StandardOpenOption.WRITE
                );

                if (!slugBaseName.isBlank()) {
                    deleteExistingImages(directory, slugBaseName);
                    Files.write(
                            directory.resolve(slugBaseName + "." + extension),
                            imageBytes,
                            StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING,
                            StandardOpenOption.WRITE
                    );
                }
                saved = true;
            } catch (IOException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }

        if (!saved) {
            throw failure == null ? new IOException("Could not save player photo.") : failure;
        }
    }

    private static StackPane createFallbackBadge(PlayerCareerStats player, String frameClass, String initialsClass, String metaClass) {
        StackPane badge = new StackPane();
        badge.getStyleClass().add(frameClass);

        Label initials = new Label(buildInitials(player));
        initials.getStyleClass().add(initialsClass);

        Label meta = new Label(valueOrDash(player.getPosition()).toUpperCase(Locale.ROOT));
        meta.getStyleClass().add(metaClass);

        VBox content = new VBox(1, initials, meta);
        content.setAlignment(Pos.CENTER);
        badge.getChildren().add(content);
        return badge;
    }

    // Сначала проверяет файловые папки, затем classpath-ресурсы.
    private static Image findImage(String baseName) {
        if (baseName == null || baseName.isBlank()) {
            return null;
        }

        for (Path directory : PHOTO_DIRECTORIES) {
            Image image = findFileImage(directory, baseName);
            if (image != null) {
                return image;
            }
        }

        for (String extension : SUPPORTED_EXTENSIONS) {
            URL resource = PlayerPhotoSupport.class.getResource(PHOTO_ROOT + baseName + "." + extension);
            if (resource == null) {
                continue;
            }

            Image image = new Image(resource.toExternalForm(), false);
            if (!image.isError()) {
                return image;
            }
        }
        return null;
    }

    private static Image findFileImage(Path directory, String baseName) {
        for (String extension : SUPPORTED_EXTENSIONS) {
            Path path = directory.resolve(baseName + "." + extension);
            if (!Files.isRegularFile(path)) {
                continue;
            }

            Image image = new Image(path.toUri().toString(), false);
            if (!image.isError()) {
                return image;
            }
        }
        return null;
    }

    private static void deleteExistingImages(Path directory, String baseName) throws IOException {
        if (baseName == null || baseName.isBlank()) {
            return;
        }

        for (String extension : SUPPORTED_EXTENSIONS) {
            Files.deleteIfExists(directory.resolve(baseName + "." + extension));
        }
    }

    private static String extensionFor(File file) throws IOException {
        String fileName = file.getName();
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == fileName.length() - 1) {
            throw new IOException("Unsupported image format.");
        }

        String extension = fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
        if (!Arrays.asList(SUPPORTED_EXTENSIONS).contains(extension)) {
            throw new IOException("Unsupported image format.");
        }
        return extension;
    }

    private static String slugify(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    private static String buildInitials(PlayerCareerStats player) {
        String name = valueOrDash(player.getNamePlayers());
        if ("-".equals(name)) {
            return "PL";
        }

        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase(Locale.ROOT);
        }

        return (parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)).toUpperCase(Locale.ROOT);
    }

    private static String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }
}
