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

            int estoqueAntes = RecursosHospitalar.estoqueMedicamentos;
            int loteReposicao = 10;

            RecursosHospitalar.registrarLog(
                    "[FARMÁCIA] " + nomeFarmaceutico + " preparando lote de " + loteReposicao
                            + " unidades. Estoque visto: " + estoqueAntes);

            simularPreparacaoLote(200, 500);

            RecursosHospitalar.estoqueMedicamentos = estoqueAntes + loteReposicao;

            RecursosHospitalar.registrarLog(
                    "[FARMÁCIA] " + nomeFarmaceutico + " repôs estoque. Novo total: "
                            + RecursosHospitalar.estoqueMedicamentos
                            + " (pode estar incorreto por race condition!)");

            double valorLote = loteReposicao * 25.50;
            double receitaAtual = RecursosHospitalar.receitaTotal;
            simularPreparacaoLote(50, 100);
            RecursosHospitalar.receitaTotal = receitaAtual + valorLote;

            ciclos++;
        }

        RecursosHospitalar.registrarLog(
                "[FARMÁCIA] " + nomeFarmaceutico + " encerrou turno. Estoque final: "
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
