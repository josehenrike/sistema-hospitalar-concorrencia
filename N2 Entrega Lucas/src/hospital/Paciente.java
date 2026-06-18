package hospital;

public class Paciente {
    private int id;
    private String nome;
    private volatile String estado;
    private int prioridade;

    public Paciente(int id, String nome, int prioridade) {
        this.id = id;
        this.nome = nome;
        this.prioridade = prioridade;
        this.estado = "aguardando";
    }

    public int getId() { return id; }
    public String getNome() { return nome; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public int getPrioridade() { return prioridade; }

    @Override
    public String toString() {
        return "Paciente{id=" + id + ", nome='" + nome + "', prioridade=" + prioridade + ", estado='" + estado + "'}";
    }
}
