public class Conquista {
    private String titulo;
    private String descricao;
    private boolean feita;
    private String codigo = ""; // nome interno da conquista na Steam, usado no link do guia

    public Conquista(String titulo, String descricao, boolean feita) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.feita = feita;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public boolean isFeita() {
        return feita;
    }

    public void setFeita(boolean feita) {
        this.feita = feita;
    }
}
