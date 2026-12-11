package view;

import es.usal.progiii.tools.Esdia;
import model.*;
import java.time.LocalDate;
import java.util.*;

public class InteractiveView extends BaseView {
    private boolean ascii;

    public InteractiveView(boolean ascii) { this.ascii = ascii; }

    
    public void iniciar() {
        int op;
        do {
            System.out.println("\n1.Nuevo 2.Listar 3.PorBancal 4.Agenda 5.Calendario 6.ExportJSON 7.ImportJSON 0.Salir");
            op = Esdia.readInt("Op: ", 0, 7);
            try {
                if (op == 1) nuevo();
                if (op == 2) lista(controlador.getCultivosOrdenadosPorSiembra());
                if (op == 3) {
                    List<String> b = controlador.getBancales();
                    for (int i = 0; i < b.size(); i++) System.out.println((i + 1) + "." + b.get(i));
                    if (!b.isEmpty()) lista(controlador.getCultivosPorBancal(b.get(Esdia.readInt("Num: ", 1, b.size()) - 1)));
                }
                if (op == 4) {
                    List<TareaCultivo> ag = controlador.getAgenda();
                    for (int i = 0; i < ag.size(); i++) System.out.println((i + 1) + "." + ag.get(i).getTarea().getFecha() + " " + ag.get(i).getTarea().getTipo());
                    int s = Esdia.readInt("Completar (0 salir): ", 0, ag.size());
                    if (s > 0) controlador.toggleCompletada(ag.get(s - 1).getCultivo(), ag.get(s - 1).getTarea());
                }
                if (op == 5) new CalendarMenu(controlador, ascii).ejecutar();
                if (op == 6) controlador.exportarJSON(Esdia.readString_ne("Fichero: "));
                if (op == 7) System.out.println("Importados: " + controlador.importarJSON(Esdia.readString_ne("Fichero: ")));
                if (op == 0) controlador.finalizar();
            } catch (Exception e) { mostrarError(e.getMessage()); }
        } while (op != 0);
    }

    public void mostrarMensaje(String m) { System.out.println(m); }
     public void mostrarError(String m) { System.out.println("Error: " + m); }
     public void finalizar() { System.out.println("Fin"); }

    private void nuevo() throws Exception {
        String esp = Esdia.readString_ne("Especie: ");
        Familia fam = pedirFam();
        System.out.println("Bancales: " + controlador.getBancales());
        String ban = Esdia.readString_ne("Bancal: ");
        LocalDate fec = pedirFec("Siembra (AAAA-MM-DD): ");
        int dias = Esdia.readInt("Dias cosecha: ", 1, 730);
        int riego = Esdia.readInt("Riego cada: ", 1, dias);
        if (!controlador.getConflictosRotacion(ban, fam, fec, null).isEmpty() && !Esdia.yesOrNo("Conflicto rotacion. ¿Seguir?")) return;
        controlador.agregarCultivo(esp, fam, ban, fec, dias, riego);
    }

    private void lista(List<Cultivo> l) throws Exception {
        for (int i = 0; i < l.size(); i++) System.out.println((i + 1) + "." + l.get(i).getEspecie() + " [" + l.get(i).getBancal() + "] " + l.get(i).getFechaSiembra());
        int s = Esdia.readInt("Detalle (0 salir): ", 0, l.size());
        if (s > 0) detalle(l.get(s - 1));
    }

    private void detalle(Cultivo c) throws Exception {
        int op;
        do {
            System.out.println("\n" + c.getEspecie() + " | Cosecha: " + c.getFechaCosecha() + " | Cosechado: " + c.isCosechado());
            List<Tarea> ts = c.getTareas();
            ts.sort(Comparator.comparing(Tarea::getFecha));
            for (int i = 0; i < ts.size(); i++) {
                Tarea t = ts.get(i);
                System.out.println((i + 1) + "." + t.getFecha() + " " + t.getTipo() + " OK:" + t.isCompletada() + " Atrasada:" + t.isAtrasada(controlador.hoy()) + " Manual:" + !t.isGenerada());
            }
            System.out.println("1.Editar 2.NuevaTarea 3.Tarea 4.Borrar 0.Volver");
            op = Esdia.readInt("Op: ", 0, 4);
            if (op == 1) {
                String esp = Esdia.readString_ne("Especie: ");
                Familia fam = pedirFam();
                String ban = Esdia.readString_ne("Bancal: ");
                LocalDate fec = pedirFec("Siembra: ");
                int d = Esdia.readInt("Dias: ", 1, 730);
                int r = Esdia.readInt("Riego: ", 1, d);
                if (controlador.getConflictosRotacion(ban, fam, fec, c).isEmpty() || Esdia.yesOrNo("Conflicto rotacion. ¿Seguir?"))
                    controlador.modificarCultivo(c, esp, fam, ban, fec, d, r);
            } else if (op == 2) {
                controlador.agregarTareaManual(c, pedirTipo(), pedirFec("Fecha: "), Esdia.readString_ne("Desc: "));
            } else if (op == 3 && !ts.isEmpty()) {
                Tarea t = ts.get(Esdia.readInt("Num: ", 1, ts.size()) - 1);
                int a = Esdia.readInt("1.Completar 2.Editar 3.Borrar: ", 1, 3);
                if (a == 1) controlador.toggleCompletada(c, t);
                if (a == 2) controlador.modificarTarea(c, t, pedirTipo(), pedirFec("Fecha: "), Esdia.readString_ne("Desc: "));
                if (a == 3) controlador.eliminarTarea(c, t);
            } else if (op == 4 && Esdia.yesOrNo("¿Borrar?")) {
                controlador.eliminarCultivo(c);
                return;
            }
        } while (op != 0);
    }

    private Familia pedirFam() {
        Familia[] f = Familia.values();
        for (int i = 0; i < f.length; i++) System.out.println((i + 1) + "." + f[i] + " (" + f[i].getEjemplos() + ")");
        return f[Esdia.readInt("Fam: ", 1, f.length) - 1];
    }

    private TipoTarea pedirTipo() {
        TipoTarea[] t = TipoTarea.values();
        for (int i = 0; i < t.length; i++) System.out.println((i + 1) + "." + t[i]);
        return t[Esdia.readInt("Tipo: ", 1, t.length) - 1];
    }

    private LocalDate pedirFec(String m) {
        while (true) {
            try { return LocalDate.parse(Esdia.readString_ne(m)); } catch (Exception e) { System.out.println("Mal formato"); }
        }
    }
}