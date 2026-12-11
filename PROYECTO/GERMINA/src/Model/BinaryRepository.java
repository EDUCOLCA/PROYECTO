package model;

import java.io.*;
import java.nio.file.Paths;
import java.util.ArrayList;

public class BinaryRepository implements IRepository {
    private ArrayList<Cultivo> cultivos;
    private File fichero;

    public BinaryRepository() {
        this.cultivos = new ArrayList<>();
        String home = System.getProperty("user.home");
        this.fichero = Paths.get(home, "germina.bin").toFile();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void cargar() throws RepositoryException {
        if (!fichero.exists()) {
            cultivos = new ArrayList<>();
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fichero))) {
            cultivos = (ArrayList<Cultivo>) ois.readObject();
        } catch (Exception e) {
            throw new RepositoryException("Error al cargar germina.bin", e);
        }
    }

    @Override
    public void guardar() throws RepositoryException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fichero))) {
            oos.writeObject(cultivos);
        } catch (Exception e) {
            throw new RepositoryException("Error al guardar germina.bin", e);
        }
    }

    @Override
    public Cultivo agregarCultivo(Cultivo c) throws RepositoryException {
        cultivos.add(c);
        return c;
    }

    @Override
    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        cultivos.remove(c);
    }

    @Override
    public void modificarCultivo(Cultivo c) throws RepositoryException {
        for (int i = 0; i < cultivos.size(); i++) {
            if (cultivos.get(i).getId().equals(c.getId())) {
                cultivos.set(i, c);
                return;
            }
        }
    }

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        return cultivos;
    }
}