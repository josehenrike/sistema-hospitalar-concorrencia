package hospital;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class RecursosHospitalar {

    public static int leitosDisponiveis = 10;

    public static int estoqueMedicamentos = 50;

    public static AtomicInteger contadorProntuarios = new AtomicInteger(0);

    public static List<String> prontuarios = Collections.synchronizedList(new ArrayList<>());

    public static double receitaTotal = 0.0;

    public static List<Paciente> filaEspera = Collections.synchronizedList(new ArrayList<>());

    public static List<String> logEventos = Collections.synchronizedList(new ArrayList<>());

    public static final ReentrantLock lockLeitos = new ReentrantLock();
    public static final ReentrantLock lockMedicamentos = new ReentrantLock();
    public static final ReentrantLock lockReceita = new ReentrantLock();

    public static void registrarLog(String msg) {
        String entrada = "[" + System.currentTimeMillis() + "] " + Thread.currentThread().getName() + " -> " + msg;
        logEventos.add(entrada);
        System.out.println(entrada);
    }
}
