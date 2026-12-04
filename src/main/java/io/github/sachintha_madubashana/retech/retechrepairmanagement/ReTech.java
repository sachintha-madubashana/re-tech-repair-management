package io.github.sachintha_madubashana.retech.retechrepairmanagement;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.WindowManager;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

public class ReTech extends Application {
    private static final String REGULAR = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-regular.ttf";
    private static final String MEDIUM = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-medium.ttf";
    private static final String SEMIBOLD = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-semibold.ttf";
    private static final String BOLD = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-bold.ttf";

    @Override
    public void start(Stage stage) throws IOException {
        loadFonts();
        Application.setUserAgentStylesheet(Objects.requireNonNull(getClass().getResource("css/main.css")).toExternalForm());
        new WindowManager().openLoginStage(stage);
    }

    public void loadFonts() {
        load(REGULAR);
        load(MEDIUM);
        load(SEMIBOLD);
        load(BOLD);
    }

    private void load(String path) {
        try (var stream = ReTech.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Font resource not found: " + path);
            }

            Font font = Font.loadFont(stream, 14);
            if (font == null) {
                throw new IllegalStateException("JavaFX could not parse the font: " + path);
            }

        } catch (IOException e) {
            throw new IllegalStateException("Error reading font: " + path, e);
        }
    }

    @Override
    public void stop() {
        HibernateSessionFactory.closeSessionFactory();
    }
}
