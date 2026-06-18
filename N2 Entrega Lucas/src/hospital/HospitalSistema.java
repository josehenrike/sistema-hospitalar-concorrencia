package hospital;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class HospitalSistema {

    public static void main(String[] args) throws InterruptedException {

        System.out.println("=============================================================");
        System.out.println("   SISTEMA HOSPITALAR — IMPLEMENTAÇÃO COM SINCRONIZAÇÃO     ");
        System.out.println("   (Semana 2 — Soluções de Concorrência)                   ");
        System.out.println("=============================================================\n");

        executarSimulacaoNormal();

        System.out.println("\n\n=============================================================");
        System.out.println("              TESTE DE STRESS (20 threads)                  ");
        System.out.println("=============================================================\n");

        executarTesteStress();
    }

    private static void executarSimulacaoNormal() throws InterruptedException {
        RecursosHospitalar.leitosDisponiveis = 10;
        RecursosHospitalar.estoqueMedicamentos = 50;
        RecursosHospitalar.contadorProntuarios.set(0);
        RecursosHospitalar.prontuarios.clear();
        RecursosHospitalar.receitaTotal = 0.0;
        RecursosHospitalar.filaEspera.clear();
        RecursosHospitalar.logEventos.clear();

        Thread t1 = new Thread(new Recepcao("Ana", 5), "Recepcao-Ana");
        Thread t2 = new Thread(new Recepcao("Carlos", 5), "Recepcao-Carlos");
        Thread t3 = new Thread(new Medico("Dr. Silva", 1), "Medico-Silva-Urgencia");
        Thread t4 = new Thread(new Medico("Dra. Lima", 2), "Medico-Lima-Geral");
        Thread t5 = new Thread(new Enfermagem("Enf. Paula"), "Enfermagem-Paula");
        Thread t6 = new Thread(new Farmacia("Farm. Roberto"), "Farmacia-Roberto");

        System.out.println(">>> Iniciando 6 threads concorrentes...\n");

        long inicio = System.currentTimeMillis();

        t1.start(); t2.start(); t3.start();
        t4.start(); t5.start(); t6.start();

        t1.join(); t2.join(); t3.join();
        t4.join(); t5.join(); t6.join();

        long duracao = System.currentTimeMillis() - inicio;

        imprimirRelatorio(duracao);
    }

    private static void executarTesteStress() throws InterruptedException {
        RecursosHospitalar.leitosDisponiveis = 30;
        RecursosHospitalar.estoqueMedicamentos = 200;
        RecursosHospitalar.contadorProntuarios.set(0);
        RecursosHospitalar.prontuarios.clear();
        RecursosHospitalar.receitaTotal = 0.0;
        RecursosHospitalar.filaEspera.clear();
        RecursosHospitalar.logEventos.clear();

        ExecutorService pool = Executors.newFixedThreadPool(20);

        List<Runnable> tarefas = new ArrayList<>();
        for (int i = 0; i < 5; i++) tarefas.add(new Recepcao("Rec" + i, 4));
        for (int i = 0; i < 5; i++) tarefas.add(new Medico("Medico" + i, (i % 2) + 1));
        for (int i = 0; i < 5; i++) tarefas.add(new Enfermagem("Enf" + i));
        for (int i = 0; i < 5; i++) tarefas.add(new Farmacia("Farm" + i));

        long inicio = System.currentTimeMillis();

        for (Runnable t : tarefas) pool.submit(t);

        pool.shutdown();
        pool.awaitTermination(60, TimeUnit.SECONDS);

        long duracao = System.currentTimeMillis() - inicio;

        System.out.println("\n>>> Stress test concluido em " + duracao + " ms");
        System.out.println("Prontuarios gerados: " + RecursosHospitalar.prontuarios.size());
        System.out.println("Contador final: " + RecursosHospitalar.contadorProntuarios.get());
        System.out.println("Leitos restantes: " + RecursosHospitalar.leitosDisponiveis);
        System.out.println("Estoque final: " + RecursosHospitalar.estoqueMedicamentos);
        System.out.printf("Receita total: R$ %.2f%n", RecursosHospitalar.receitaTotal);

        verificarDuplicatasStress();
    }

    private static void verificarDuplicatasStress() {
        Map<String, Integer> ids = new HashMap<>();
        int duplicatas = 0;
        for (String p : RecursosHospitalar.prontuarios) {
            String id = p.split("->")[0].trim();
            ids.put(id, ids.getOrDefault(id, 0) + 1);
        }
        for (Map.Entry<String, Integer> entry : ids.entrySet()) {
            if (entry.getValue() > 1) {
                duplicatas++;
                System.out.println("  *** DUPLICATA: " + entry.getKey() + " aparece " + entry.getValue() + " vezes! ***");
            }
        }
        if (duplicatas == 0) {
            System.out.println("  OK — Nenhuma duplicata de prontuario no stress test.");
        }
        if (RecursosHospitalar.leitosDisponiveis < 0) {
            System.out.println("  *** LEITOS NEGATIVOS: " + RecursosHospitalar.leitosDisponiveis + " ***");
        } else {
            System.out.println("  OK — Leitos nunca ficaram negativos.");
        }
        if (RecursosHospitalar.estoqueMedicamentos < 0) {
            System.out.println("  *** ESTOQUE NEGATIVO: " + RecursosHospitalar.estoqueMedicamentos + " ***");
        } else {
            System.out.println("  OK — Estoque nunca ficou negativo.");
        }
    }

    private static void imprimirRelatorio(long duracaoMs) {
        System.out.println("\n=============================================================");
        System.out.println("                    RELATÓRIO FINAL                        ");
        System.out.println("=============================================================");
        System.out.println("Duracao total da simulacao: " + duracaoMs + " ms");
        System.out.println();

        System.out.println("--- ANALISE DE PRONTUARIOS ---");
        System.out.println("Contador final (AtomicInteger): " + RecursosHospitalar.contadorProntuarios.get());
        System.out.println("Prontuarios na lista: " + RecursosHospitalar.prontuarios.size());

        Map<String, Integer> idsProntuarios = new HashMap<>();
        int duplicatas = 0;
        for (String p : RecursosHospitalar.prontuarios) {
            String id = p.split("->")[0].trim();
            idsProntuarios.put(id, idsProntuarios.getOrDefault(id, 0) + 1);
        }
        for (Map.Entry<String, Integer> entry : idsProntuarios.entrySet()) {
            if (entry.getValue() > 1) {
                duplicatas++;
                System.out.println("  *** PRONTUARIO DUPLICADO: " + entry.getKey()
                        + " aparece " + entry.getValue() + " vezes! ***");
            }
        }
        if (duplicatas == 0) {
            System.out.println("  OK — Nenhuma duplicata. AtomicInteger funcionou corretamente.");
        }

        System.out.println("\n--- ANALISE DE LEITOS ---");
        System.out.println("Leitos disponiveis restantes: " + RecursosHospitalar.leitosDisponiveis);
        if (RecursosHospitalar.leitosDisponiveis < 0) {
            System.out.println("  *** LEITOS NEGATIVOS — BUG! ***");
        } else {
            System.out.println("  OK — ReentrantLock protegeu o acesso aos leitos.");
        }

        System.out.println("\n--- ANALISE DE MEDICAMENTOS ---");
        System.out.println("Estoque final de medicamentos: " + RecursosHospitalar.estoqueMedicamentos);
        if (RecursosHospitalar.estoqueMedicamentos < 0) {
            System.out.println("  *** ESTOQUE NEGATIVO — BUG! ***");
        } else {
            System.out.println("  OK — ReentrantLock compartilhado entre Farmacia e Enfermagem funcionou.");
        }

        System.out.println("\n--- ANALISE DE RECEITA ---");
        int totalPacientes = RecursosHospitalar.prontuarios.size();
        double receitaEsperada = (totalPacientes * 150.0) + (6 * 10 * 25.50);
        System.out.printf("Receita registrada:  R$ %.2f%n", RecursosHospitalar.receitaTotal);
        System.out.printf("Receita esperada:    R$ %.2f%n", receitaEsperada);
        double diferenca = receitaEsperada - RecursosHospitalar.receitaTotal;
        if (Math.abs(diferenca) > 0.01) {
            System.out.printf("  *** DIFERENCA: R$ %.2f ***%n", diferenca);
        } else {
            System.out.println("  OK — Receita correta. lockReceita funcionou.");
        }

        System.out.println("\n--- FILA DE ESPERA RESTANTE ---");
        System.out.println("Pacientes ainda na fila: " + RecursosHospitalar.filaEspera.size());
        long naoAtendidos = RecursosHospitalar.filaEspera.stream()
                .filter(p -> p != null && p.getEstado().equals("aguardando"))
                .count();
        if (naoAtendidos > 0) {
            System.out.println("  Pacientes nao atendidos: " + naoAtendidos);
        }

        System.out.println("\n--- TOTAL DE EVENTOS NO LOG ---");
        System.out.println("Eventos: " + RecursosHospitalar.logEventos.size());

        System.out.println("\n=============================================================");
        System.out.println("   MECANISMOS DE SINCRONIZACAO APLICADOS:                  ");
        System.out.println("=============================================================");
        System.out.println(" 1. AtomicInteger     — contadorProntuarios (race condition)");
        System.out.println(" 2. ReentrantLock     — leitos, medicamentos, receita");
        System.out.println(" 3. Semaphore(2,fair) — limita atendimentos simultaneos");
        System.out.println("                        (evita starvation com fairness=true)");
        System.out.println(" 4. synchronizedList  — filaEspera, prontuarios, logEventos");
        System.out.println(" 5. synchronized block — buscarPaciente() na fila");
        System.out.println(" 6. volatile          — estado do Paciente");
        System.out.println(" 7. ExecutorService   — gerencia pool no teste de stress");
        System.out.println("=============================================================\n");
    }
}
