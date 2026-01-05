
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println(Color.PURPLE + "\n╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║               WELCOME TO NUMBER GUESSING GAME                        ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        String again;

        do {
            showMenu();
            System.out.print(Color.BLUE + "\n🔄 Play Again? (yes/no): " + Color.RESET);
            again = SCANNER.nextLine();

        } while (again.equalsIgnoreCase("yes"));

        System.out.print(Color.BLUE + "\n📊 Do you want to see the Hall of Fame? (yes/no): " + Color.RESET);
        String op = SCANNER.nextLine();

        if (op.equalsIgnoreCase("yes")) {
            new NumberGuessingGame(0, 0, 0).displayPerformance();
        }

        System.out.println(Color.GREEN + "\n╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║           THANK YOU FOR PLAYING! SEE YOU AGAIN!                      ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════╝" + Color.RESET);
    }

    public static void showMenu() {
        System.out.println(Color.BLUE + "\n╔══════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    SELECT DIFFICULTY LEVEL                           ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy HH:mm"));
        System.out.println(Color.YELLOW + "   📅 Today: " + today + Color.RESET);

        System.out.println(Color.BLUE + "\n   ┌────────────────────────────────────────────────────────────┐");
        System.out.println("   │        " + Color.GREEN + "1. Easy Level   " + Color.YELLOW + "(75 - 100)  " + Color.BLUE + "— " +Color.GREEN + "7 attempts" + Color.BLUE + "            │");
        System.out.println("   │        " + Color.YELLOW + "2. Medium Level " + Color.YELLOW + "(50 - 100)  " + Color.BLUE + "— " + Color.YELLOW + "5 attempts" + Color.BLUE + "            │");
        System.out.println("   │        " + Color.RED + "3. Hard Level   " + Color.YELLOW + "(1 - 100)   " + Color.BLUE + "— " + Color.RED + "4 attempts" + Color.BLUE + "            │");
        System.out.println("   │        " + Color.PURPLE + "4. Extreme Level" + Color.YELLOW + "(1 - 500)   " + Color.BLUE + "— " + Color.PURPLE + "7 attempts" + Color.BLUE + "            │");
        System.out.println("   └────────────────────────────────────────────────────────────┘" + Color.RESET);

        System.out.print(Color.BLUE + "\n🎮 Choose an option (1–4): " + Color.RESET);
        String option = SCANNER.nextLine();

        switch (option) {
            case "1" -> {
                System.out.println(Color.GREEN + "\n🎯 Starting EASY level..." + Color.RESET);
                new NumberGuessingGame(75, 100, 7).run();
            }
            case "2" -> {
                System.out.println(Color.YELLOW + "\n🎯 Starting MEDIUM level..." +Color.RESET);
                new NumberGuessingGame(50, 100, 5).run();
            }
            case "3" -> {
                System.out.println(Color.RED + "\n🎯 Starting HARD level..." + Color.RESET);
                new NumberGuessingGame(1, 100, 4).run();
            }
            case "4" -> {
                System.out.println(Color.PURPLE + "\n🎯 Starting EXTREME level..." + Color.RESET);
                new NumberGuessingGame(1, 500, 7).run();
            }
            default -> System.out.println(Color.RED + "❌ Invalid option! Please choose 1-4." + Color.RESET);
        }
    }
}