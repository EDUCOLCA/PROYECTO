package controller;

import model.*;
import view.BaseView;

import java.time.LocalDate;
import java.util.List;

public class Controller {
    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista) {
        this.modelo = modelo;
        this.vista = vista;
        this.vista.setControlador(this);
    }

    public void iniciar() {
        try {
            int cargados = modelo.cargarDatos();
            if (cargados > 0) {
                vista.mostrarMensaje("Se han cargado " + cargados + " cultivos previos.");
            } else {
                vista.mostrarMensaje("No hay datos previos. Primera ejecución.");
            }
        } catch (RepositoryException e) {
            vista.mostrarError("Aviso al cargar datos: " + e.getMessage());
        }
        vista.iniciar();
    }

    public void finalizar() {
        try {
            modelo.guardarDatos();
            vista.mostrarMensaje("Datos guardados correctamente.");
        } catch (RepositoryException e) {
            vista.mostrarError("Error al guardar datos: " + e.getMessage());
        }
        vista.finalizar();
    }

    public LocalDate hoy() {
        return LocalDate.now();
    }

    // Métodos puente hacia el modelo
    public List<Cultivo> getConflictosRotacion(String bancal, Familia familia, LocalDate fecha, Cultivo ignorar) throws RepositoryException {
        return modelo.getConflictosRotacion(bancal, familia, fecha, ignorar);
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasCosecha, int riegoCada) throws HuertoException, RepositoryException {
        return modelo.agregarCultivo(especie, familia, bancal, fechaSiembra, diasCosecha, riegoCada);
    }

    public void modificarCultivo(Cultivo c, String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasCosecha, int riegoCada) throws HuertoException, RepositoryException {
        modelo.modificarCultivo(c, especie, familia, bancal, fechaSiembra, diasCosecha, riegoCada);
    }

    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        modelo.eliminarCultivo(c);
    }

    public List<Cultivo> getCultivosOrdenadosPorSiembra() throws RepositoryException {
        return modelo.getCultivosOrdenadosPorSiembra();
    }

    public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        return modelo.getCultivosPorBancal(bancal);
    }

    public List<String> getBancales() throws RepositoryException {
        return modelo.getBancales();
    }

    public void agregarTareaManual(Cultivo c, TipoTarea tipo, LocalDate fecha, String desc) throws RepositoryException {
        modelo.agregarTareaManual(c, tipo, fecha, desc);
    }

    public void toggleCompletada(Cultivo c, Tarea t) throws RepositoryException {
        modelo.toggleCompletada(c, t);
    }

    public void modificarTarea(Cultivo c, Tarea t, TipoTarea tipo, LocalDate fecha, String desc) throws RepositoryException {
        modelo.modificarTarea(c, t, tipo, fecha, desc);
    }

    public void eliminarTarea(Cultivo c, Tarea t) throws RepositoryException {
        modelo.eliminarTarea(c, t);
    }

    public List<TareaCultivo> getAgenda() throws RepositoryException {
        return modelo.getAgenda();
    }

    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo) throws RepositoryException {
        return modelo.getTareas(desde, hasta, bancal, tipo);
    }

    public void exportarJSON(String fichero) throws BackupIOException, RepositoryException {
        modelo.exportarJSON(fichero);
    }

    public int importarJSON(String fichero) throws BackupIOException, RepositoryException {
        return modelo.importarJSON(fichero);
    }
}