package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Model {
    private IRepository repositorio;
    private IBackupIO exportador;
    private boolean guardarCadaOperacion;

    public Model(IRepository repositorio, IBackupIO exportador, boolean guardarCadaOperacion) {
        this.repositorio = repositorio;
        this.exportador = exportador;
        this.guardarCadaOperacion = guardarCadaOperacion;
    }

    public int cargarDatos() throws RepositoryException {
        repositorio.cargar();
        return repositorio.getTodosLosCultivos().size();
    }

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();
    }

    private void autoGuardar() throws RepositoryException {
        if (guardarCadaOperacion) {
            repositorio.guardar();
        }
    }

    // Regla de rotación: misma familia (salvo OTRAS) en el mismo bancal a menos de 3 años
    public List<Cultivo> getConflictosRotacion(String bancal, Familia familia, LocalDate fechaSiembra, Cultivo ignorar) throws RepositoryException {
        List<Cultivo> conflictos = new ArrayList<>();
        if (familia == Familia.OTRAS) {
            return conflictos;
        }
        String bancalNorm = bancal.trim().toUpperCase();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (ignorar != null && c.getId().equals(ignorar.getId())) {
                continue;
            }
            if (c.getBancal().equals(bancalNorm) && c.getFamilia() == familia) {
                long diasDiferencia = Math.abs(ChronoUnit.DAYS.between(c.getFechaSiembra(), fechaSiembra));
                if (diasDiferencia < 365 * 3) {
                    conflictos.add(c);
                }
            }
        }
        return conflictos;
    }

    public Cultivo agregarCultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasCosecha, int riegoCada) throws HuertoException, RepositoryException {
        validarDatosCultivo(especie, diasCosecha, riegoCada);
        Cultivo nuevo = new Cultivo(especie, familia, bancal, fechaSiembra, diasCosecha, riegoCada);
        generarTareasAutomaticas(nuevo);
        repositorio.agregarCultivo(nuevo);
        autoGuardar();
        return nuevo;
    }

    public void modificarCultivo(Cultivo c, String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasCosecha, int riegoCada) throws HuertoException, RepositoryException {
        validarDatosCultivo(especie, diasCosecha, riegoCada);
        boolean regenerar = !c.getEspecie().equals(especie) || !c.getFechaSiembra().equals(fechaSiembra)
                || c.getDiasHastaCosecha() != diasCosecha || c.getRiegoCadaDias() != riegoCada;

        c.setEspecie(especie);
        c.setFamilia(familia);
        c.setBancal(bancal);
        c.setFechaSiembra(fechaSiembra);
        c.setDiasHastaCosecha(diasCosecha);
        c.setRiegoCadaDias(riegoCada);

        if (regenerar) {
            // Borramos tareas generadas pendientes y conservamos completadas y manuales
            List<Tarea> conservadas = new ArrayList<>();
            for (Tarea t : c.getTareas()) {
                if (!t.isGenerada() || t.isCompletada()) {
                    conservadas.add(t);
                }
            }
            c.setTareas(conservadas);
            generarTareasAutomaticas(c);
        }
        repositorio.modificarCultivo(c);
        autoGuardar();
    }

    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        repositorio.eliminarCultivo(c);
        autoGuardar();
    }

    private void validarDatosCultivo(String especie, int diasCosecha, int riegoCada) throws HuertoException {
        if (especie == null || especie.trim().isEmpty()) {
            throw new HuertoException("La especie no puede estar vacía.");
        }
        if (diasCosecha < 1 || diasCosecha > 730) {
            throw new HuertoException("Los días hasta cosecha deben estar entre 1 y 730.");
        }
        if (riegoCada < 1 || riegoCada > diasCosecha) {
            throw new HuertoException("La frecuencia de riego debe estar entre 1 y los días hasta cosecha.");
        }
    }

    private void generarTareasAutomaticas(Cultivo c) {
        LocalDate siembra = c.getFechaSiembra();
        LocalDate cosecha = c.getFechaCosecha();

        if (!yaExisteCompletada(c, TipoTarea.SIEMBRA, null)) {
            c.getTareas().add(new Tarea(TipoTarea.SIEMBRA, siembra, "Siembra de " + c.getEspecie(), true));
        }

        LocalDate fechaRiego = siembra.plusDays(c.getRiegoCadaDias());
        while (fechaRiego.isBefore(cosecha)) {
            if (!yaExisteCompletada(c, TipoTarea.RIEGO, fechaRiego)) {
                c.getTareas().add(new Tarea(TipoTarea.RIEGO, fechaRiego, "Riego de " + c.getEspecie(), true));
            }
            fechaRiego = fechaRiego.plusDays(c.getRiegoCadaDias());
        }

        LocalDate fechaAbono = siembra.plusDays(c.getDiasHastaCosecha() / 2);
        if (!yaExisteCompletada(c, TipoTarea.ABONADO, null)) {
            c.getTareas().add(new Tarea(TipoTarea.ABONADO, fechaAbono, "Abonado de " + c.getEspecie(), true));
        }

        if (!yaExisteCompletada(c, TipoTarea.COSECHA, null)) {
            c.getTareas().add(new Tarea(TipoTarea.COSECHA, cosecha, "Cosecha de " + c.getEspecie(), true));
        }
    }

    private boolean yaExisteCompletada(Cultivo c, TipoTarea tipo, LocalDate fecha) {
        for (Tarea t : c.getTareas()) {
            if (t.isCompletada() && t.getTipo() == tipo) {
                if (fecha == null || t.getFecha().equals(fecha)) {
                    return true;
                }
            }
        }
        return false;
    }

    // Gestión de tareas dentro de un cultivo
    public void agregarTareaManual(Cultivo c, TipoTarea tipo, LocalDate fecha, String descripcion) throws RepositoryException {
        c.getTareas().add(new Tarea(tipo, fecha, descripcion, false));
        repositorio.modificarCultivo(c);
        autoGuardar();
    }

    public void toggleCompletada(Cultivo c, Tarea t) throws RepositoryException {
        t.setCompletada(!t.isCompletada());
        if (t.getTipo() == TipoTarea.COSECHA) {
            c.setCosechado(t.isCompletada());
        }
        repositorio.modificarCultivo(c);
        autoGuardar();
    }

    public void modificarTarea(Cultivo c, Tarea t, TipoTarea tipo, LocalDate fecha, String desc) throws RepositoryException {
        t.setTipo(tipo);
        t.setFecha(fecha);
        t.setDescripcion(desc);
        repositorio.modificarCultivo(c);
        autoGuardar();
    }

    public void eliminarTarea(Cultivo c, Tarea t) throws RepositoryException {
        c.getTareas().remove(t);
        repositorio.modificarCultivo(c);
        autoGuardar();
    }

    // Listados y consultas
    public List<Cultivo> getCultivosOrdenadosPorSiembra() throws RepositoryException {
        List<Cultivo> lista = new ArrayList<>(repositorio.getTodosLosCultivos());
        lista.sort(Comparator.comparing(Cultivo::getFechaSiembra).reversed());
        return lista;
    }

    public List<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        List<Cultivo> resultado = new ArrayList<>();
        for (Cultivo c : getCultivosOrdenadosPorSiembra()) {
            if (c.getBancal().equalsIgnoreCase(bancal.trim())) {
                resultado.add(c);
            }
        }
        return resultado;
    }

    public List<String> getBancales() throws RepositoryException {
        List<String> bancales = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (!bancales.contains(c.getBancal())) {
                bancales.add(c.getBancal());
            }
        }
        return bancales;
    }

    // Agenda: tareas pendientes hasta dentro de 7 días, incluidas las atrasadas
    public List<TareaCultivo> getAgenda() throws RepositoryException {
        LocalDate limite = LocalDate.now().plusDays(7);
        List<TareaCultivo> agenda = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            for (Tarea t : c.getTareas()) {
                if (!t.isCompletada() && !t.getFecha().isAfter(limite)) {
                    agenda.add(new TareaCultivo(c, t));
                }
            }
        }
        agenda.sort(Comparator.comparing(tc -> tc.getTarea().getFecha()));
        return agenda;
    }

    // Consulta filtrada para el calendario
    public List<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo) throws RepositoryException {
        List<TareaCultivo> resultado = new ArrayList<>();
        for (Cultivo c : repositorio.getTodosLosCultivos()) {
            if (bancal != null && !c.getBancal().equalsIgnoreCase(bancal)) {
                continue;
            }
            for (Tarea t : c.getTareas()) {
                if (tipo != null && t.getTipo() != tipo) {
                    continue;
                }
                if (!t.getFecha().isBefore(desde) && !t.getFecha().isAfter(hasta)) {
                    resultado.add(new TareaCultivo(c, t));
                }
            }
        }
        resultado.sort(Comparator.comparing(tc -> tc.getTarea().getFecha()));
        return resultado;
    }

    // Exportar e Importar JSON
    public void exportarJSON(String fichero) throws BackupIOException, RepositoryException {
        exportador.exportarCultivos(repositorio.getTodosLosCultivos(), fichero);
    }

    public int importarJSON(String fichero) throws BackupIOException, RepositoryException {
        List<Cultivo> importados = exportador.importarCultivos(fichero);
        List<Cultivo> actuales = repositorio.getTodosLosCultivos();
        int contador = 0;

        for (Cultivo imp : importados) {
            boolean existe = false;
            for (Cultivo act : actuales) {
                if (act.getId().equals(imp.getId())) {
                    existe = true;
                    break;
                }
            }
            if (!existe) {
                repositorio.agregarCultivo(imp);
                contador++;
            }
        }
        if (contador > 0) {
            autoGuardar();
        }
        return contador;
    }
}