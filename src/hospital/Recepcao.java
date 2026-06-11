package hospital;

public class Recepcao implements Runnable {

    private final String nomeRecepcionista;
    private final int quantidadePacientes;

    public Recepcao(String nome, int qtd) {
        this.nomeRecepcionista = nome;
        this.quantidadePacientes = qtd;
    }

    @Override
    public void run() {
        for (int i = 0; i < quantidadePacientes; i++) {

            int numProntuario = RecursosHospitalar.contadorProntuarios;
            simularProcessamento(50, 150);
            RecursosHospitalar.contadorProntuarios = numProntuario + 1;

            String nomePaciente = nomeRecepcionista + "_Paciente_" + i;
            int prioridade = (int) (Math.random() * 3) + 1;
            Paciente p = new Paciente(numProntuario, nomePaciente, prioridade);

            RecursosHospitalar.filaEspera.add(p);

            String prontuario = "PRONTUARIO#" + numProntuario + " -> " + nomePaciente;
            RecursosHospitalar.prontuarios.add(prontuario);

            RecursosHospitalar.registrarLog(
                    "[RECEPÇÃO] " + nomeRecepcionista + " registrou prontuário #" + numProntuario
                            + " para " + nomePaciente + " (prioridade " + prioridade + ")");

            double taxa = 150.00;
            double receitaAtual = RecursosHospitalar.receitaTotal;
            simularProcessamento(10, 30);
            RecursosHospitalar.receitaTotal = receitaAtual + taxa;
        }
    }

    private void simularProcessamento(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + (long) (Math.random() * (maxMs - minMs)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
