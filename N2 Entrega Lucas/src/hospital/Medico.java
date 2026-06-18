package hospital;

import java.util.concurrent.Semaphore;

public class Medico implements Runnable {

    private final String nomeMedico;
    private final int especialidade;

    public static final Semaphore semaforoAtendimento = new Semaphore(2, true);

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
                        "[MEDICO] " + nomeMedico + " sem paciente na fila. Tentativa "
                                + tentativasSemPaciente + "/" + MAX_TENTATIVAS);
                simularProcessamento(200, 400);
                continue;
            }
            tentativasSemPaciente = 0;

            try {
                semaforoAtendimento.acquire();

                RecursosHospitalar.registrarLog(
                        "[MEDICO] " + nomeMedico + " iniciando atendimento: " + paciente.getNome());

                paciente.setEstado("em_atendimento");
                simularProcessamento(300, 700);

                RecursosHospitalar.lockLeitos.lock();
                try {
                    if (RecursosHospitalar.leitosDisponiveis > 0) {
                        RecursosHospitalar.leitosDisponiveis--;
                        paciente.setEstado("internado");
                        RecursosHospitalar.registrarLog(
                                "[MEDICO] " + nomeMedico + " internou " + paciente.getNome()
                                        + " | Leitos restantes: " + RecursosHospitalar.leitosDisponiveis);
                    } else {
                        paciente.setEstado("alta");
                        RecursosHospitalar.registrarLog(
                                "[MEDICO] " + nomeMedico + " deu alta para " + paciente.getNome() + " (sem leitos)");
                    }
                } finally {
                    RecursosHospitalar.lockLeitos.unlock();
                }

                simularProcessamento(100, 300);
                atendimentos++;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                semaforoAtendimento.release();
            }
        }

        if (tentativasSemPaciente >= MAX_TENTATIVAS) {
            RecursosHospitalar.registrarLog(
                    "[MEDICO] " + nomeMedico + " encerrou por excesso de espera. Atendeu " + atendimentos + "/5 pacientes.");
        } else {
            RecursosHospitalar.registrarLog(
                    "[MEDICO] " + nomeMedico + " encerrou turno. Total atendidos: " + atendimentos);
        }
    }

    private synchronized Paciente buscarPaciente() {
        synchronized (RecursosHospitalar.filaEspera) {
            for (int i = 0; i < RecursosHospitalar.filaEspera.size(); i++) {
                Paciente p = RecursosHospitalar.filaEspera.get(i);
                if (p != null && p.getEstado().equals("aguardando")) {
                    if (especialidade == 1 && p.getPrioridade() != 1)
                        continue;
                    RecursosHospitalar.filaEspera.remove(i);
                    return p;
                }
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
