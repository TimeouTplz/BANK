import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("1. Пошаговый режим");
        System.out.println("2. Автоматический режим");
        System.out.print("(1 или 2): ");

        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            Simulation simStep = new Simulation(2, 2, 2, 1.0, 3.0, 4.0);
            simStep.runStepByStep(60);
        }

        if (choice.equals("2")) {
            Simulation simAuto = new Simulation(7, 5, 7, 1.0, 3.0, 2.0);
            simAuto.runAutomatic(10000);
        }

        scanner.close();
    }
}
