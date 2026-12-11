package view;

import controller.Controller;
import es.usal.progiii.calendar.*;
import es.usal.progiii.tools.Esdia;
import model.*;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class CalendarMenu {
    private ConsoleCalendar cal = new ConsoleCalendar();
    private Controller ctrl;
    private LocalDate ref;
    private String bancal = null;
    private TipoTarea tipo = null;
    private boolean mes = true;

    public CalendarMenu(Controller ctrl, boolean ascii) {
        this.ctrl = ctrl;
        this.cal.setModoAscii(ascii);
        this.ref = ctrl.hoy();
    }

    public void ejecutar() {
        int op;
        do {
            dibujar();
            System.out.println("1.Mes 2.Semana 3.Ant 4.Sig 5.Fecha 6.Hoy 7.Bancal 8.Tipo 9.Limpiar 0.Salir");
            op = Esdia.readInt("Op: ", 0, 9);
            try {
                if (op == 1) mes = true;
                if (op == 2) mes = false;
                if (op == 3) ref = mes ? ref.minusMonths(1) : ref.minusWeeks(1);
                if (op == 4) ref = mes ? ref.plusMonths(1) : ref.plusWeeks(1);
                if (op == 5) ref = LocalDate.parse(Esdia.readString("AAAA-MM-DD: "));
                if (op == 6) ref = ctrl.hoy();
                if (op == 7) {
                    List<String> b = ctrl.getBancales();
                    for (int i = 0; i < b.size(); i++) System.out.println((i + 1) + "." + b.get(i));
                    if (!b.isEmpty()) bancal = b.get(Esdia.readInt("Num: ", 1, b.size()) - 1);
                }
                if (op == 8) {
                    TipoTarea[] t = TipoTarea.values();
                    for (int i = 0; i < t.length; i++) System.out.println((i + 1) + "." + t[i]);
                    tipo = t[Esdia.readInt("Num: ", 1, t.length) - 1];
                }
                if (op == 9) { bancal = null; tipo = null; }
            } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
        } while (op != 0);
    }

    private void dibujar() {
        try {
            cal.limpiarEventos();
            cal.setHoy(ctrl.hoy());
            cal.setSubtitulo("Bancal: " + (bancal == null ? "todos" : bancal) + " | Tipo: " + (tipo == null ? "todos" : tipo));
            LocalDate d = mes ? YearMonth.from(ref).atDay(1) : ref.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate h = mes ? YearMonth.from(ref).atEndOfMonth() : ref.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

            for (TareaCultivo tc : ctrl.getTareas(d, h, bancal, tipo)) {
                Tarea t = tc.getTarea();
                EventStyle st = t.isCompletada() ? EventStyle.COMPLETADO : (t.isAtrasada(ctrl.hoy()) ? EventStyle.ATRASADO : EventStyle.NORMAL);
                cal.agregarEvento(t.getFecha(), t.getTipo() + " " + tc.getCultivo().getEspecie() + " (" + tc.getCultivo().getBancal() + ")", st);
            }
            if (mes) cal.imprimirMes(YearMonth.from(ref));
            else cal.imprimirSemana(ref);
        } catch (Exception e) { System.out.println("Error: " + e.getMessage()); }
    }
}