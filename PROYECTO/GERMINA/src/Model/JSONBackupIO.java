package model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JSONBackupIO implements IBackupIO {
    private Gson gson;

    public JSONBackupIO() {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter().nullSafe())
                .create();
    }

    @Override
    public void exportarCultivos(List<Cultivo> cultivos, String nombreFichero) throws BackupIOException {
        File f = Paths.get(System.getProperty("user.home"), nombreFichero).toFile();
        try (Writer writer = new FileWriter(f)) {
            gson.toJson(cultivos, writer);
        } catch (Exception e) {
            throw new BackupIOException("No se pudo exportar a JSON", e);
        }
    }

    @Override
    public List<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException {
        File f = Paths.get(System.getProperty("user.home"), nombreFichero).toFile();
        try (Reader reader = new FileReader(f)) {
            Type listType = new TypeToken<ArrayList<Cultivo>>(){}.getType();
            List<Cultivo> lista = gson.fromJson(reader, listType);
            return (lista != null) ? lista : new ArrayList<>();
        } catch (Exception e) {
            throw new BackupIOException("No se pudo importar el JSON", e);
        }
    }

    @Override
    public String getDescripcion() {
        return "JSON";
    }

    // Adaptador dado en el enunciado para que Gson entienda LocalDate
    private static class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate fecha) throws IOException {
            out.value(fecha.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            return LocalDate.parse(in.nextString());
        }
    }
}