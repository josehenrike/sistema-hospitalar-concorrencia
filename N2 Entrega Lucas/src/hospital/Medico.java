package hospital;

public class Medico implements Runnable {

    private final String nomeMedico;
    private final int especialidade;

    public Medico(String nome, int especialidade) {
        this.nomeMedico = nome;
        this.especialidade = especialidade;
    }

    @Override
    public void run() {
        int atendimentos = 0;
        int tentativasSemPaciente = 0;
        final int MAX_TENTATIVAS = 20;

        while (atendimentos < 5 && tentativasSemPaciente < MAX_TENTATIVAS) {

            Paciente paciente = buscarPaciente();

            if (paciente == null) {
                tentativasSemPaciente++;
                RecursosHospitalar.registrarLog(
                        "[MÉDICO] " + nomeMedico + " sem paciente na fila! Tentativa "
                                + tentativasSemPaciente + "/" + MAX_TENTATIVAS
                                + (especialidade == 1 ? " (só atende urgência — STARVATION para outros!)" : ""));
                simularProcessamento(200, 400);
                continue;
            }
            tentativasSemPaciente = 0;

            RecursosHospitalar.registrarLog(
                    "[MÉDICO] " + nomeMedico + " iniciando atendimento: " + paciente.getNome());

            paciente.setEstado("em_atendimento");
            simularProcessamento(300, 700);

            if (RecursosHospitalar.leitosDisponiveis > 0) {
                simularProcessamento(50, 150);
                RecursosHospitalar.leitosDisponiveis--;
                paciente.setEstado("internado");
                RecursosHospitalar.registrarLog(
                        "[MÉDICO] " + nomeMedico + " internou " + paciente.getNome()
                                + " | Leitos restantes: " + RecursosHospitalar.leitosDisponiveis
                                + (RecursosHospitalar.leitosDisponiveis < 0 ? " *** NEGATIVO! BUG! ***" : ""));
            } else {
                paciente.setEstado("alta");
                RecursosHospitalar.registrarLog(
                        "[MÉDICO] " + nomeMedico + " deu alta para " + paciente.getNome() + " (sem leitos)");
            }

            RecursosHospitalar.registrarLog(
                    "[MÉDICO] " + nomeMedico + " aguardando enfermagem liberar medicamento...");
            simularProcessamento(100, 300);

            atendimentos++;
        }

        if (tentativasSemPaciente >= MAX_TENTATIVAS) {
            RecursosHospitalar.registrarLog(
                    "*** [STARVATION] " + nomeMedico + " encerrou por excesso de espera!"
                            + " Atendeu apenas " + atendimentos + "/5 pacientes."
                            + (especialidade == 1 ? " Pacientes de baixa prioridade ocuparam todos os leitos!" : "")
                            + " ***");
        } else {
            RecursosHospitalar.registrarLog(
                    "[MÉDICO] " + nomeMedico + " encerrou turno. Total atendidos: " + atendimentos);
        }
    }

    private Paciente buscarPaciente() {
        for (int i = 0; i < RecursosHospitalar.filaEspera.size(); i++) {
            try {
                Paciente p = RecursosHospitalar.filaEspera.get(i);
                if (p != null && p.getEstado().equals("aguardando")) {
                    if (especialidade == 1 && p.getPrioridade() != 1)
                        continue;
                    RecursosHospitalar.filaEspera.remove(i);
                    return p;
                }
            } catch (IndexOutOfBoundsException e) {
                RecursosHospitalar.registrarLog(
                        "[MÉDICO] " + nomeMedico + " [ERRO CONCORRÊNCIA] IndexOutOfBounds ao acessar fila!");
            }
        }
        return null;
    }

    private void simularProcessamento(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + (long) (Math.random() * (maxMs - minMs)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
