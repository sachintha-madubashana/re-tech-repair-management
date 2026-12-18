package io.github.sachintha_madubashana.retech.retechrepairmanagement;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.navigation.WindowManager;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.HibernateException;

import java.io.IOException;

@Slf4j
public class ReTech extends Application {
    private static final String REGULAR = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-regular.ttf";
    private static final String MEDIUM = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-medium.ttf";
    private static final String SEMIBOLD = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-semibold.ttf";
    private static final String BOLD = "/io/github/sachintha_madubashana/retech/retechrepairmanagement/font/inter-bold.ttf";

    @Override
    public void start(Stage stage) {
        log.info("Application starting.");
        loadFonts();
        Application.setUserAgentStylesheet(Application.STYLESHEET_MODENA);
        try {
            new WindowManager().openLoginStage(stage);
        } catch (Exception e) {
            log.error("Failed to open login stage.", e);
        }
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
                log.error("Font resource not found: {}", path);
            }

            Font font = Font.loadFont(stream, 14);
            if (font == null) {
                log.error("JavaFX could not parse the font: {}", path);
            }

        } catch (IOException e) {
            log.error("Error reading font: {}", path, e);
        }
    }

    @Override
    public void stop() {
        log.info("Application shutting down.");
        try {
            HibernateSessionFactory.closeSessionFactory();
        } catch (HibernateException e) {
            log.error("Failed to close Hibernate session factory.", e);
        }
    }
}
