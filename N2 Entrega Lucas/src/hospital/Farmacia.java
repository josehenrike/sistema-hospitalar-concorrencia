package hospital;

public class Farmacia implements Runnable {

    private final String nomeFarmaceutico;

    public Farmacia(String nome) {
        this.nomeFarmaceutico = nome;
    }

    @Override
    public void run() {
        int ciclos = 0;

        while (ciclos < 6) {
            simularPreparacaoLote(400, 800);

            int loteReposicao = 10;

            RecursosHospitalar.registrarLog(
                    "[FARMACIA] " + nomeFarmaceutico + " preparando lote de " + loteReposicao + " unidades.");

            simularPreparacaoLote(200, 500);

            RecursosHospitalar.lockMedicamentos.lock();
            try {
                RecursosHospitalar.estoqueMedicamentos += loteReposicao;
                RecursosHospitalar.registrarLog(
                        "[FARMACIA] " + nomeFarmaceutico + " repôs estoque. Novo total: "
                                + RecursosHospitalar.estoqueMedicamentos);
            } finally {
                RecursosHospitalar.lockMedicamentos.unlock();
            }

            double valorLote = loteReposicao * 25.50;
            RecursosHospitalar.lockReceita.lock();
            try {
                simularPreparacaoLote(50, 100);
                RecursosHospitalar.receitaTotal += valorLote;
            } finally {
                RecursosHospitalar.lockReceita.unlock();
            }

            ciclos++;
        }

        RecursosHospitalar.registrarLog(
                "[FARMACIA] " + nomeFarmaceutico + " encerrou turno. Estoque final: "
                        + RecursosHospitalar.estoqueMedicamentos);
    }

    private void simularPreparacaoLote(int minMs, int maxMs) {
        try {
            Thread.sleep(minMs + (long) (Math.random() * (maxMs - minMs)));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
