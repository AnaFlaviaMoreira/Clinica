package org.clinica;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

// A classe foi renomeada para ClinicaApplication
public class ClinicaApplication extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        // Carrega o FXML da View de Pacientes
        FXMLLoader fxmlLoader = new FXMLLoader(ClinicaApplication.class.getResource("PacienteView.fxml"));

        // Define o tamanho da janela
        // O tamanho (800x600) é bom para acomodar a TableView
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);

        stage.setTitle("Gerenciamento de Pacientes");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}