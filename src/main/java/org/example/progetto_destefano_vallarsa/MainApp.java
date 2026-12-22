package org.example.progetto_destefano_vallarsa;

import com.google.gson.JsonParseException;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.util.function.Function;

public class MainApp extends Application {

    private final TableView<Giocatore> tabella = new TableView<>();

    @Override
    public void start(Stage stage) {
        aggiungiColonna("Nome", Giocatore::nome);
        aggiungiColonna("Cognome", Giocatore::cognome);
        aggiungiColonna("Squadra", Giocatore::squadra);
        aggiungiColonna("Ruolo", Giocatore::ruolo);
        aggiungiColonna("Numero", Giocatore::numero);

        TextField nome = campo("Nome");
        TextField cognome = campo("Cognome");
        TextField squadra = campo("Squadra");
        TextField numero = campo("Numero");
        ComboBox<String> ruolo = new ComboBox<>();
        ruolo.getItems().addAll("Portiere", "Difensore", "Centrocampista", "Attaccante");
        ruolo.setPromptText("Ruolo");

        Button aggiungi = new Button("Aggiungi");
        aggiungi.setOnAction(e -> {
            if (nome.getText().isBlank() || cognome.getText().isBlank()
                    || squadra.getText().isBlank() || ruolo.getValue() == null) {
                errore("Compila tutti i campi.");
                return;
            }
            try {
                int n = Integer.parseInt(numero.getText().trim());
                if (n < 1 || n > 99) {
                    errore("Il numero di maglia deve essere tra 1 e 99.");
                    return;
                }
                tabella.getItems().add(new Giocatore(nome.getText().trim(),
                        cognome.getText().trim(), squadra.getText().trim(), ruolo.getValue(), n));
                nome.clear();
                cognome.clear();
                squadra.clear();
                numero.clear();
                ruolo.setValue(null);
            } catch (NumberFormatException ex) {
                errore("Il numero di maglia deve essere un numero intero.");
            }
        });

        Button elimina = new Button("Elimina selezionato");
        elimina.setOnAction(e -> {
            int i = tabella.getSelectionModel().getSelectedIndex();
            if (i >= 0) tabella.getItems().remove(i);
        });

        Button apri = new Button("Apri JSON");
        apri.setOnAction(e -> {
            File f = chooser().showOpenDialog(stage);
            if (f == null) return;
            try {
                tabella.getItems().setAll(JsonStorage.leggi(f.toPath()));
            } catch (IOException | JsonParseException ex) {
                errore("Lettura fallita: " + ex.getMessage());
            }
        });

        Button salva = new Button("Salva JSON");
        salva.setOnAction(e -> {
            File f = chooser().showSaveDialog(stage);
            if (f == null) return;
            try {
                JsonStorage.scrivi(f.toPath(), tabella.getItems());
            } catch (IOException ex) {
                errore("Scrittura fallita: " + ex.getMessage());
            }
        });

        VBox root = new VBox(10, tabella,
                new HBox(10, nome, cognome, squadra),
                new HBox(10, ruolo, numero, aggiungi),
                new HBox(10, elimina, apri, salva));
        root.setPadding(new Insets(10));

        stage.setTitle("Gestione calciatori");
        stage.setScene(new Scene(root, 650, 450));
        stage.show();
    }

    private <T> void aggiungiColonna(String titolo, Function<Giocatore, T> valore) {
        TableColumn<Giocatore, T> colonna = new TableColumn<>(titolo);
        colonna.setCellValueFactory(c -> new ReadOnlyObjectWrapper<>(valore.apply(c.getValue())));
        colonna.setPrefWidth(120);
        tabella.getColumns().add(colonna);
    }

    private TextField campo(String suggerimento) {
        TextField t = new TextField();
        t.setPromptText(suggerimento);
        return t;
    }

    private FileChooser chooser() {
        FileChooser fc = new FileChooser();
        fc.setInitialDirectory(new File(System.getProperty("user.dir")));
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("File JSON", "*.json"));
        fc.setInitialFileName("giocatori.json");
        return fc;
    }

    private void errore(String messaggio) {
        new Alert(Alert.AlertType.ERROR, messaggio).showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}