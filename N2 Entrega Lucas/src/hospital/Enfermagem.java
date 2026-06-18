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
                    "[ENFERMAGEM] " + nomeEnfermeira + " iniciando ronda de medicacao...");

            RecursosHospitalar.lockMedicamentos.lock();
            try {
                if (RecursosHospitalar.estoqueMedicamentos > 0) {
                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira + " reservando medicamento... (estoque atual: "
                                    + RecursosHospitalar.estoqueMedicamentos + ")");

                    simularRonda(100, 200);

                    RecursosHospitalar.estoqueMedicamentos -= 3;

                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira + " administrou medicamentos | Estoque restante: "
                                    + RecursosHospitalar.estoqueMedicamentos);
                } else {
                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira + " SEM ESTOQUE! Pacientes sem medicacao!");
                }
            } finally {
                RecursosHospitalar.lockMedicamentos.unlock();
            }

            simularRonda(300, 600);

            synchronized (RecursosHospitalar.prontuarios) {
                if (!RecursosHospitalar.prontuarios.isEmpty()) {
                    int idx = RecursosHospitalar.prontuarios.size() - 1;
                    String atualizacao = RecursosHospitalar.prontuarios.get(idx)
                            + " | Medicado por " + nomeEnfermeira;
                    RecursosHospitalar.prontuarios.set(idx, atualizacao);
                    RecursosHospitalar.registrarLog(
                            "[ENFERMAGEM] " + nomeEnfermeira + " atualizou prontuario #" + idx);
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
