package com.smartgovernance;

import com.smartgovernance.controller.PengajuanController;
import com.smartgovernance.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Titik awal aplikasi Smart Governance.
 * Kelas ini hanya menyiapkan tampilan utama dan controller.
 */
public class Main extends Application {

    private static final double LEBAR_AWAL = 1150;
    private static final double TINGGI_AWAL = 750;

    /**
     * Menyiapkan tampilan, controller, dan jendela utama aplikasi.
     *
     * @param stage jendela utama JavaFX
     */
    @Override
    public void start(Stage stage) {
        MainView view = new MainView();
        PengajuanController controller = new PengajuanController(view);
        controller.initialize();

        Scene scene = new Scene(view.getRoot(), LEBAR_AWAL, TINGGI_AWAL);
        scene.getStylesheets().add(
                getClass().getResource("/com/smartgovernance/style.css").toExternalForm()
        );

        stage.setTitle("Smart Governance");
        stage.setMinWidth(950);
        stage.setMinHeight(650);
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Menjalankan aplikasi JavaFX.
     *
     * @param args argumen dari command line
     */
    public static void main(String[] args) {
        launch(args);
    }
}
