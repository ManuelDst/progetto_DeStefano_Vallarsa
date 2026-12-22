package org.example.progetto_destefano_vallarsa;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class JsonStorage {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static List<Giocatore> leggi(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            // TypeToken indica a Gson che si tratta di una lista di Giocatore
            List<Giocatore> lista = GSON.fromJson(reader, new TypeToken<List<Giocatore>>() {}.getType());
            return lista != null ? lista : new ArrayList<>(); // null se il file è vuoto
        }
    }

    public static void scrivi(Path file, List<Giocatore> giocatori) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(new ArrayList<>(giocatori), writer);
        }
    }
}