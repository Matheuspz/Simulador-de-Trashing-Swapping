import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Simulador {

    public void run() {

        int[] ram = new int[5];
        int[] disco = new int[5]; // disco com tamanho 5
        int counter = 1;
        Scanner scan = new Scanner(System.in);
        Random rand = new Random();

        boolean addingPhase = true; // enquanto true, ainda estamos adicionando novos "processos/páginas"
        int passo = 0;

        while (passo <= 50) {
            try {
                Thread.sleep(800);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            // leitura de entrada não bloqueante (q para quit, w para liberar RAM random)
            try {
                if (System.in.available() > 0) {
                    String input = scan.nextLine();
                    if (input.equalsIgnoreCase("q")) {
                        System.out.println("Encerrando execução...");
                        System.exit(0);
                    }
                    if (input.equalsIgnoreCase("w")) {
                        System.out.println("Memoria Liberada aleatoriamente (RAM)...");
                        int a = randomNonZeroOrAnyIndexToClear(ram, rand);
                        ram[a] = 0;
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }

            if (addingPhase) {
                // Preenche RAM até ficar cheia (somente adiciona se houver espaço na RAM)
                if (!isFull(ram)) {
                    dispatch(ram, counter);
                    System.out.println("DISPATCH -> adicionado " + counter + " na RAM");
                    counter++;
                } else {
                    // Só manda para o disco quando a RAM estiver cheia
                    if (!isFull(disco)) {
                        moveRamToDisk(ram, disco, rand);
                    } else {
                        // Ambos cheios: entra na fase de trashing (sem adicionar novos valores)
                        addingPhase = false;
                        System.out.println("AMBIENTE LOTADO — Iniciando fase de TRASHING (nenhum novo valor será adicionado)");
                    }
                }
            } else {
                // FASE DE TRASHING: RAM e DISCO já estão cheios -> apenas 1 troca por iteração
                int ri = randomNonZeroIndex(ram, rand);
                int di = randomNonZeroIndex(disco, rand);
                if (ri >= 0 && di >= 0) {
                    int valRam = ram[ri];
                    int valDisk = disco[di];
                    ram[ri] = valDisk;
                    disco[di] = valRam;
                    System.out.println("TROCA (TRASHING): RAM valor " + valRam + " <-> DISCO valor " + valDisk
                            + " (RAM->DISCO: " + valRam + " ; DISCO->RAM: " + valDisk + ")");
                }
            }

            printValues(passo, ram, disco);
            passo++;
        }

        System.out.println("Simulação finalizada.");
        scan.close();
    }

    // Envia um valor da RAM para o primeiro slot vazio do disco.
    private void moveRamToDisk(int[] ram, int[] disco, Random rand) {
        int diskEmpty = firstEmptyIndex(disco);
        int ramIndex = randomNonZeroIndex(ram, rand);
        if (diskEmpty >= 0 && ramIndex >= 0) {
            int valRam = ram[ramIndex];
            int valDisk = disco[diskEmpty]; // provavelmente 0 (vazio)
            // realiza a "troca": coloca valor da RAM no DISCO, RAM fica liberada (0)
            disco[diskEmpty] = valRam;
            ram[ramIndex] = 0;
            System.out.println("SWAP TO DISK: RAM valor " + valRam + " -> DISCO (antes DISCO valor " + valDisk + ")"
                    + " (RAM->DISCO: " + valRam + " ; DISCO->RAM: " + valDisk + ")");
        }
    }

    // Insere o "counter" em um slot vazio da RAM (como antes)
    public void dispatch(int[] ram, int counter) {
        for (int i = 0; i < ram.length; i++) {
            if (ram[i] == 0) {
                ram[i] = counter;
                break;
            }
        }
    }

    // Retorna true se o array não possui zeros (ou seja, está cheio)
    private boolean isFull(int[] arr) {
        return Arrays.stream(arr).noneMatch(n -> n == 0);
    }

    private boolean hasNonZero(int[] arr) {
        return Arrays.stream(arr).anyMatch(n -> n != 0);
    }

    private int firstEmptyIndex(int[] arr) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == 0) return i;
        }
        return -1;
    }

    // Seleciona um índice aleatório que contenha um valor != 0; retorna -1 se não existir
    private int randomNonZeroIndex(int[] arr, Random rand) {
        int[] indices = Arrays.stream(range(arr.length))
                .filter(i -> arr[i] != 0)
                .toArray();
        if (indices.length == 0) return -1;
        return indices[rand.nextInt(indices.length)];
    }

    // Se não houver índice não-zero, retorna um índice qualquer (usado para liberar)
    private int randomNonZeroOrAnyIndexToClear(int[] arr, Random rand) {
        int idx = randomNonZeroIndex(arr, rand);
        if (idx >= 0) return idx;
        return rand.nextInt(arr.length);
    }

    // utilitário para criar um IntStream de 0..n-1 (sem usar streams explícitos repetidos)
    private int[] range(int n) {
        int[] r = new int[n];
        for (int i = 0; i < n; i++) r[i] = i;
        return r;
    }

    // Imprime os arrays — agora sem mencionar posições; swaps já informam quais valores foram trocados
    public void printValues(int x, int[] ram, int[] disco) {
        System.out.println("PASSO " + x);
        System.out.println("R " + Arrays.toString(ram));
        System.out.println("D " + Arrays.toString(disco));
        System.out.println("---------------------------------");
    }
}
