import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Выберите режим симуляции:");
        System.out.println("1. Пошаговый режим (демонстрация первых 15 шагов)");
        System.out.println("2. Автоматический режим (10000 заявок)");
        System.out.println("3. Оба режима подряд");
        System.out.print("Ваш выбор (1, 2 или 3): ");

        String choice = scanner.nextLine();

        if (choice.equals("1") || choice.equals("3")) {
            System.out.println("\n=========================================");
            Simulation simStep = new Simulation(2, 2, 4, 1.0, 3.0, 2.0);
            simStep.runStepByStep(15);
        }

        if (choice.equals("2") || choice.equals("3")) {
            System.out.println("\n=========================================");
            Simulation simAuto = new Simulation(2, 2, 4, 1.0, 3.0, 2.0);
            simAuto.runAutomatic(10000);
        }

        scanner.close();
    }
}
