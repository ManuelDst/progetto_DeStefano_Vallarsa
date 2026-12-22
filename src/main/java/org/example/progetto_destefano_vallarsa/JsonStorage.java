package org.example.progetto_destefano_vallarsa;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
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
            List<Giocatore> lista = GSON.fromJson(reader, new TypeToken<List<Giocatore>>() {}.getType());
            if (lista == null) {
                return new ArrayList<>(); // file vuoto
            }
            // controlla che ogni elemento sia davvero un giocatore
            for (Giocatore g : lista) {
                if (g == null || manca(g.nome()) || manca(g.cognome()) || manca(g.squadra())
                        || manca(g.ruolo()) || g.numero() < 1 || g.numero() > 99) {
                    throw new JsonParseException("il file non contiene un elenco di giocatori valido.");
                }
            }
            return lista;
        }
    }

    public static void scrivi(Path file, List<Giocatore> giocatori) throws IOException {
        try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            GSON.toJson(new ArrayList<>(giocatori), writer);
        }
    }

    private static boolean manca(String testo) {
        return testo == null || testo.isBlank();
    }
}