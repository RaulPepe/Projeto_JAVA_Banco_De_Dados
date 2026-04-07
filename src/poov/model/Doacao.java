package poov.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Doacao {
    private long codigo;
    private LocalDate data;
    private LocalTime hora;
    private double volume;
    private Doador doador;
    private Situacao situacao;

    // Getters e Setters
    public long getCodigo() { return codigo; }
    public void setCodigo(long codigo) { this.codigo = codigo; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public LocalTime getHora() { return hora; }
    public void setHora(LocalTime hora) { this.hora = hora; }
    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }
    public Doador getDoador() { return doador; }
    public void setDoador(Doador doador) { this.doador = doador; }
    public Situacao getSituacao() { return situacao; }
    public void setSituacao(Situacao situacao) { this.situacao = situacao; }

    @Override
    public String toString() {
        return String.format("Doação ID: %d | Data: %s | Hora: %s | Volume: %.2fml | Doador: %s", 
            codigo, data, hora, volume, (doador != null ? doador.getNome() : "N/A"));
    }
}
