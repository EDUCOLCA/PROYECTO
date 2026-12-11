package model;

public class TareaCultivo {
    private Cultivo cultivo;
    private Tarea tarea;

    public TareaCultivo(Cultivo cultivo, Tarea tarea) {
        this.cultivo = cultivo;
        this.tarea = tarea;
    }

    public Cultivo getCultivo() { return cultivo; }
    public Tarea getTarea() { return tarea; }
}