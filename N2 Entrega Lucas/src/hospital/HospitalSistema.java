package hospital;

import java.util.HashMap;
import java.util.Map;

public class HospitalSistema {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=============================================================");
        System.out.println("   SISTEMA HOSPITALAR — IMPLEMENTAÇÃO SEM SINCRONIZAÇÃO     ");
        System.out.println("   (Demonstração de Problemas de Concorrência)              ");
        System.out.println("=============================================================\n");

        Thread t1 = new Thread(new Recepcao("Ana", 5), "Recepcao-Ana");
        Thread t2 = new Thread(new Recepcao("Carlos", 5), "Recepcao-Carlos");

        Thread t3 = new Thread(new Medico("Dr. Silva", 1), "Medico-Silva-Urgencia");
        Thread t4 = new Thread(new Medico("Dra. Lima", 2), "Medico-Lima-Geral");

        Thread t5 = new Thread(new Enfermagem("Enf. Paula"), "Enfermagem-Paula");

        Thread t6 = new Thread(new Farmacia("Farm. Roberto"), "Farmacia-Roberto");

        System.out.println(">>> Iniciando " + 6 + " threads concorrentes...\n");

        long inicio = System.currentTimeMillis();

        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t5.start();
        t6.start();

        t1.join();
        t2.join();
        t3.join();
        t4.join();
        t5.join();
        t6.join();

        long duracao = System.currentTimeMillis() - inicio;

        imprimirRelatorio(duracao);
    }

    private static void imprimirRelatorio(long duracaoMs) {
        System.out.println("\n=============================================================");
        System.out.println("                    RELATÓRIO FINAL                        ");
        System.out.println("=============================================================");
        System.out.println("Duração total da simulação: " + duracaoMs + " ms");
        System.out.println();

        System.out.println("--- ANÁLISE DE PRONTUÁRIOS ---");
        System.out.println("Contador final: " + RecursosHospitalar.contadorProntuarios);
        System.out.println("Prontuários na lista: " + RecursosHospitalar.prontuarios.size());

        Map<String, Integer> idsProntuarios = new HashMap<>();
        int duplicatas = 0;
        for (String p : RecursosHospitalar.prontuarios) {
            String id = p.split("->")[0].trim();
            idsProntuarios.put(id, idsProntuarios.getOrDefault(id, 0) + 1);
        }
        for (Map.Entry<String, Integer> entry : idsProntuarios.entrySet()) {
            if (entry.getValue() > 1) {
                duplicatas++;
                System.out.println("  *** PRONTUÁRIO DUPLICADO: " + entry.getKey()
                        + " aparece " + entry.getValue() + " vezes! (Race Condition) ***");
            }
        }
        if (duplicatas == 0) {
            System.out.println("  (Nenhuma duplicata detectada nesta execução — rode novamente)");
        }

        System.out.println("\n--- ANÁLISE DE LEITOS ---");
        System.out.println("Leitos disponíveis restantes: " + RecursosHospitalar.leitosDisponiveis);
        if (RecursosHospitalar.leitosDisponiveis < 0) {
            System.out.println("  *** LEITOS NEGATIVOS: " + RecursosHospitalar.leitosDisponiveis
                    + " — Race Condition confirmada! Mais pacientes internados do que leitos existiam! ***");
        }

        System.out.println("\n--- ANÁLISE DE MEDICAMENTOS ---");
        System.out.println("Estoque final de medicamentos: " + RecursosHospitalar.estoqueMedicamentos);
        if (RecursosHospitalar.estoqueMedicamentos < 0) {
            System.out.println("  *** ESTOQUE NEGATIVO: Race Condition entre Enfermagem e Farmácia! ***");
        }

        System.out.println("\n--- ANÁLISE DE RECEITA ---");
        int totalPacientesRegistrados = RecursosHospitalar.prontuarios.size();

        double receitaEsperada = (totalPacientesRegistrados * 150.0) + (6 * 10 * 25.50);
        System.out.printf("Receita registrada:  R$ %.2f%n", RecursosHospitalar.receitaTotal);
        System.out.printf("Receita esperada:    R$ %.2f%n", receitaEsperada);
        double diferenca = receitaEsperada - RecursosHospitalar.receitaTotal;
        if (Math.abs(diferenca) > 0.01) {
            System.out.printf("  *** DIFERENÇA: R$ %.2f — Transações perdidas por Race Condition! ***%n", diferenca);
        }

        System.out.println("\n--- FILA DE ESPERA RESTANTE ---");
        System.out.println("Pacientes ainda na fila: " + RecursosHospitalar.filaEspera.size());
        long naoAtendidos = RecursosHospitalar.filaEspera.stream()
                .filter(p -> p != null && p.getEstado().equals("aguardando"))
                .count();
        if (naoAtendidos > 0) {
            System.out.println("  *** STARVATION: " + naoAtendidos
                    + " paciente(s) nunca foram atendidos! ***");
        }

        System.out.println("\n--- TOTAL DE EVENTOS REGISTRADOS NO LOG ---");
        System.out.println("Eventos: " + RecursosHospitalar.logEventos.size());

        System.out.println("\n=============================================================");
        System.out.println("   PROBLEMAS DE CONCORRÊNCIA OBSERVADOS NESTA EXECUÇÃO:    ");
        System.out.println("=============================================================");
        System.out.println(" 1. Race Condition  — contadorProntuarios, receitaTotal,");
        System.out.println("                      leitosDisponiveis, estoqueMedicamentos");
        System.out.println(" 2. Deadlock Pot.   — Médico (paciente→medicamento) vs");
        System.out.println("                      Enfermagem (medicamento→paciente)");
        System.out.println(" 3. Starvation      — Pacientes leves ignorados por Dr. Silva");
        System.out.println(" 4. ConcurMod. Exc. — ArrayList não é thread-safe");
        System.out.println("=============================================================\n");
    }
}
