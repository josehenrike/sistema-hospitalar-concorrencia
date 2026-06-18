package hospital;

import java.util.ArrayList;
import java.util.List;

public class RecursosHospitalar {

    public static int leitosDisponiveis = 10;

    public static int estoqueMedicamentos = 50;

    public static int contadorProntuarios = 0;

    public static List<String> prontuarios = new ArrayList<>();

    public static double receitaTotal = 0.0;

    public static List<Paciente> filaEspera = new ArrayList<>();

    public static List<String> logEventos = new ArrayList<>();

    public static void registrarLog(String msg) {
        String entrada = "[" + System.currentTimeMillis() + "] " + Thread.currentThread().getName() + " -> " + msg;
        logEventos.add(entrada);
        System.out.println(entrada);
    }
}
