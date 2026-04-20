package bank.service;

import bank.model.AppState;
import com.google.gson.*;
import java.io.*;
import java.lang.reflect.Type;
import java.time.LocalDateTime;

public class StorageService {

    private static final String STATE_FILE = "state.json";
    private final Gson gson;

    public StorageService() {
        gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>) (src, typeOfSrc, context)
                                -> new JsonPrimitive(src.toString()))
                .registerTypeAdapter(LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>) (json, type, context)
                                -> LocalDateTime.parse(json.getAsString()))
                .setPrettyPrinting()
                .create();
    }

    public void save(AppState state) throws IOException {
        try (FileWriter writer = new FileWriter(STATE_FILE)) {
            gson.toJson(state, writer);
        }
    }

    public AppState load() throws IOException {
        try (FileReader reader = new FileReader(STATE_FILE)) {
            return gson.fromJson(reader, AppState.class);
        }
    }
}