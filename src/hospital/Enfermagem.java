package hospital;

public class Enfermagem implements Runnable {

    private final String nomeEnfermeira;

    public Enfermagem(String nome) {
        this.nomeEnfermeira = nome;
    }

    @Override
    public void run() {
        int rodadas = 0;

        while (rodadas < 8) {
            simularRonda(200, 500);

            RecursosHospitalar.registrarLog(
                    "[ENFERMAGEM] " + nomeEnfermeira + " iniciando ronda de medicação...");

            if (RecursosHospitalar.estoqueMedicamentos > 0) {
                RecursosHospitalar.registrarLog(
                        "[ENFERMAGEM] " + nomeEnfermeira + " reservando medicamento... (estoque atual: "
                                + RecursosHospitalar.estoqueMedicamentos + ")");

                simularRonda(100, 200);

                int estoqueAtual = RecursosHospitalar.estoqueMedicamentos;
                RecursosHospitalar.estoqueMedicamentos = estoqueAtual - 3;

                RecursosHospitalar.registrarLog(
                        "[ENFERMAGEM] " + nomeEnfermeira + " administrou medicamentos | Estoque restante: "
                                + RecursosHospitalar.estoqueMedicamentos
                                + (RecursosHospitalar.estoqueMedicamentos < 0
                                        ? " *** NEGATIVO! BUG DE CONCORRÊNCIA! ***"
                                        : ""));
            } else {
                RecursosHospitalar.registrarLog(
                        "[ENFERMAGEM] " + nomeEnfermeira + " SEM ESTOQUE! Pacientes sem medicação!");
            }

            RecursosHospitalar.registrarLog(
                    "[ENFERMAGEM] " + nomeEnfermeira + " aguardando médico liberar prontuário...");
            simularRonda(300, 600);

            if (!RecursosHospitalar.prontuarios.isEmpty()) {
                int idx = RecursosHospitalar.prontuarios.size() - 1;
                try {
                    String atualizacao = RecursosHospitalar.prontuarios.get(idx)
                            + " | Medicado por " + nomeEnfermeira;
                    RecursosHospitalar.prontuarios.set(idx, atualizacao);
                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira + " atualizou prontuário #" + idx);
                } catch (IndexOutOfBoundsException e) {
                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira
                                    + " [ERRO CONCORRÊNCIA] Prontuário removido durante acesso!");
                }
            }

            rodadas++;
        }

        RecursosHospitalar.registrarLog(
                "[ENFERMAGEM] " + nomeEnfermeira + " encerrou turno.");
    }

    private void simularRonda(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + (long) (Math.random() * (maxMs - minMs)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
