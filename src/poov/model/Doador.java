package poov.model;

public class Doador {
    private long codigo;
    private String nome;
    private String cpf;
    private String contato;
    private TipoSanguineo tipoSanguineo;
    private Rh rh;
    private boolean tipoERhCorretos;
    private Situacao situacao;

    // Getters e Setters
    public long getCodigo() { return codigo; }
    public void setCodigo(long codigo) { this.codigo = codigo; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }
    public TipoSanguineo getTipoSanguineo() { return tipoSanguineo; }
    public void setTipoSanguineo(TipoSanguineo tipoSanguineo) { this.tipoSanguineo = tipoSanguineo; }
    public Rh getRh() { return rh; }
    public void setRh(Rh rh) { this.rh = rh; }
    public boolean isTipoERhCorretos() { return tipoERhCorretos; }
    public void setTipoERhCorretos(boolean tipoERhCorretos) { this.tipoERhCorretos = tipoERhCorretos; }
    public Situacao getSituacao() { return situacao; }
    public void setSituacao(Situacao situacao) { this.situacao = situacao; }

    @Override
    public String toString() {
        return String.format("ID: %d | Nome: %s | CPF: %s | Tipo: %s%s | Analisado: %s | Situação: %s", 
            codigo, nome, cpf, tipoSanguineo, rh, (tipoERhCorretos ? "SIM" : "NÃO"), situacao);
    }
}
