package app;

import controller.Controller;
import model.*;
import view.BaseView;
import view.InteractiveView;

public class App {
    public static void main(String[] args) {
        boolean guardarCadaOperacion = false; // por defecto "exit"
        boolean modoAscii = false;

        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--ascii")) {
                modoAscii = true;
            } else if (args[i].equals("--save")) {
                if (i + 1 < args.length && args[i + 1].equals("each")) {
                    guardarCadaOperacion = true;
                    i++;
                } else if (i + 1 < args.length && args[i + 1].equals("exit")) {
                    guardarCadaOperacion = false;
                    i++;
                } else {
                    mostrarUso();
                    return;
                }
            } else {
                mostrarUso();
                return;
            }
        }

        IRepository repo = new BinaryRepository();
        IBackupIO backup = new JSONBackupIO();
        Model modelo = new Model(repo, backup, guardarCadaOperacion);
        BaseView vista = new InteractiveView(modoAscii);
        Controller controlador = new Controller(modelo, vista);

        controlador.iniciar();
    }

    private static void mostrarUso() {
        System.out.println("Uso: java -jar germina.jar [--save each|exit] [--ascii]");
    }
}