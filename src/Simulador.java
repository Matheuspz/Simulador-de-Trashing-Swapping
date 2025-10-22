import java.io.IOException;
import java.util.Arrays;
import java.util.Random;
import java.util.Scanner;

public class Simulador {

    public void run()  {

        int[] ram = new int[5];
        int[] disco = new int[1];
        int cpu = 0;
        int counter = 1;
        Scanner scan = new Scanner(System.in);

        int x = 0;
        while (x <= 20) {

            try {
                Thread.sleep(1000); // espera 3 segundos
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            if (!Arrays.stream(disco).allMatch(n -> n == 0)) {
                do {
                    swap(ram, disco);
                    printValues(x, ram, disco);

                    try {
                        Thread.sleep(3000); // espera 3 segundos
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    try {
                        if (System.in.available() > 0) {
                            String input = scan.nextLine();
                            if (input.equalsIgnoreCase("q")) {
                                System.out.println("Encerrando execução...");
                                System.exit(0);
                            }
                            if (input.equalsIgnoreCase("w")) {
                                System.out.println("Memoria Liberada...");
                                Random rand = new Random();
                                int a = rand.nextInt(ram.length);
                                ram[a] = 0;
                            }
                        }
                    } catch (IOException e) {
                        e.printStackTrace();
                    }

                } while (!Arrays.stream(disco).allMatch(n -> n == 0));
            }



            if (Arrays.stream(ram).noneMatch(n -> n == 0)) {
                swap(ram, disco);
            }
            dispatch(ram,counter);
            counter++;
            cpu++;

            printValues(x,ram,disco);

            x++;
        }
    }


    public void swap(int[] ram, int[] disco) {

        Random rand = new Random();
        int a = rand.nextInt(ram.length);

        for (int j = 0; j < disco.length; j++) {
            if(disco[j] == 0) {
                System.out.println("SWAPPING");
                int temp = ram[a];
                ram[a] = disco[j];
                disco[j] = temp;
                break;
            }

            if(Arrays.stream(ram).noneMatch(n -> n == 0)){
                System.out.println("TRASHING");
                int temp = ram[a];
                ram[a] = disco[j];
                disco[j] = temp;
                break;
            }

            for(int i = 0; i < ram.length; i++) {
                if(ram[i] != 0) {
                    continue;
                }
                System.out.println("LIMPO");
                int temp = ram[i];
                ram[i] = disco[j];
                disco[j] = temp;
            }
        }
    }

    public void dispatch(int[] ram, int counter) {
        for (int i = 0; i < ram.length; i++) {
            if(ram[i] == 0) {
                ram[i] = counter;
                break;
            }
        }
    }

    public void printValues(int x, int[] ram, int[] disco) {
        System.out.println("R " + Arrays.toString(ram));
        System.out.println(" ");
        System.out.println("D " + Arrays.toString(disco));
        System.out.println("---------------------------------");
    }

}
