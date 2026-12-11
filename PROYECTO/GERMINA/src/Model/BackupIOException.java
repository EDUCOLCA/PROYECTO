package model;

public class BackupIOException extends Exception {
    public BackupIOException(String mensaje) {
        super(mensaje);
    }
    public BackupIOException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}