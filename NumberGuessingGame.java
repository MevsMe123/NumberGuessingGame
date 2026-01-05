
import java.io.*;
import java.text.NumberFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class NumberGuessingGame {
   //Constructor input
    private final int min;
    private final int max;
    private final int attempts;
    private final int secretNumber;
    private final int hintNumber;

    // Analytics
    private final ArrayList<Integer> guessHistory = new ArrayList<>();
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    // Hint system
    private int hintTokens = 2;

    //special files
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final String SCORE_FILE = "highScore.txt";
    private static final String PERFORMANCE_FILE = "performance.txt";

    // Constructor
    public NumberGuessingGame(int min, int max, int attempts) {
        this.min = min;
        this.max = max;
        this.attempts = attempts;
        this.secretNumber = min + (int) (Math.random() * (max - min + 1));
        this.hintNumber = (int) (Math.random() * (attempts + 1));
    }

    // Start Game
    public void run() {
        this.startTime = LocalDateTime.now();
        System.out.println(Color.BLUE + "\n⏳ Game started at: " + startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + Color.RESET);
        printSeparator("=", 50);
        System.out.println(Color.CYAN + "🎯 Guess a number between " + min + " and " + max + Color.RESET);
        System.out.println(Color.CYAN + "📊 You have " + attempts + " attempts" + Color.RESET);
        printSeparator("-", 50);

        int currentAttempt = 1;
        int lowRange = min;
        int highRange = max;

        while (currentAttempt <= attempts) {
            System.out.println(Color.YELLOW + "\n═════════ Attempt " + currentAttempt + "/" + attempts + " ═════════" + Color.RESET);

            int guess = getValidInput(Color.YELLOW + "➤ Enter guess (" + lowRange + " - " + highRange + "): " + Color.RESET);
            guessHistory.add(guess);

            if (guess == secretNumber) {
                System.out.println(Color.GREEN + "\n╔══════════════════════════════════════════════════╗");
                System.out.println("║                🎉 CONGRATULATIONS!               ║");
                System.out.println("║           You found the number " +
                        String.format("%3d", secretNumber) + "!              ║");
                System.out.println("╚══════════════════════════════════════════════════╝" + Color.RESET);
                this.endTime = LocalDateTime.now();
                printSummary(currentAttempt, true);
                updateHighScore(currentAttempt);
                return;
            }

            int diff = Math.abs(secretNumber - guess);

            // Improved feedback messages with better formatting
            System.out.println();
            if (diff == 1)
                System.out.println(Color.GREEN + "   🔥 Very Close! (off by 1)" + Color.RESET);
            else if (diff <= 5)
                System.out.println(Color.YELLOW + "   🌡 Warm! (off by " + diff + ")" + Color.RESET);
            else if (diff <= 10)
                System.out.println(Color.ORANGE + "   ❄ Cold! (off by " + diff + ")" + Color.RESET);
            else if (guess > secretNumber)
                System.out.println(Color.RED + "   📈 Too High!" + Color.RESET);
            else
                System.out.println(Color.RED + "   📉 Too Low!" + Color.RESET);

            // Update range
            if (guess < secretNumber) {
                lowRange = Math.max(lowRange, guess + 1);
                System.out.println(Color.CYAN + "   ↗ New range: " + lowRange + " - " + highRange + Color.RESET);
            } else {
                highRange = Math.min(highRange, guess - 1);
                System.out.println(Color.CYAN + "   ↘ New range: " + lowRange + " - " + highRange + Color.RESET);
            }

            // Hint option with better formatting
            if (hintTokens > 0 && currentAttempt < attempts) {
                System.out.print(Color.BLUE + "\n💡 Do you want a hint? (" + hintTokens + " left) (yes/no): " + Color.RESET);
                String choice = SCANNER.nextLine();
                if (choice.equalsIgnoreCase("yes")) {
                    showHint();
                    hintTokens--;
                }
            }

            currentAttempt++;
        }

        this.endTime = LocalDateTime.now();
        System.out.println(Color.RED + "\n╔══════════════════════════════════════════════════╗");
        System.out.println("║                 ❌ GAME OVER!                 ║");
        System.out.println("║           You're out of attempts!            ║");
        System.out.println("╚══════════════════════════════════════════════════╝" + Color.RESET);
        printSummary(attempts, false);
    }

    // Valid Input
    private int getValidInput(String msg) {
        while (true) {
            try {
                System.out.print(msg);
                int num = Integer.parseInt(SCANNER.nextLine());
                if (num >= min && num <= max) return num;
                System.out.println(Color.RED + "   ⚠ Out of range! Please enter between " + min + " and " + max + Color.RESET);
            } catch (Exception e) {
                System.out.println(Color.RED + "   ❌ Invalid input! Please enter a valid number." + Color.RESET);
            }
        }
    }

    // Hint System with improved formatting
    private void showHint() {
        printSeparator("~", 40);
        System.out.println(Color.PURPLE + "🔍 HINT TIME!" + Color.RESET);
        System.out.println(Color.PURPLE + "   • The number is " + (secretNumber % 2 == 0 ? "EVEN" : "ODD") + Color.RESET);
        System.out.println(Color.PURPLE + "   • It's between " + Math.max(min, secretNumber - attempts) +
                " and " + Math.min(max, secretNumber + attempts) + Color.RESET);

        // Additional hint based on attempts used
        int hintType = guessHistory.size() % 3;
        switch (hintType) {
            case 0 -> System.out.println(Color.PURPLE + "   • The number is " +
                    (secretNumber > max/2 ? "greater than " + max/2 : "less than or equal to " + max/2) + Color.RESET);
            case 1 -> System.out.println(Color.PURPLE + "   • Last digit is: " + (secretNumber % 10) + Color.RESET);
            case 2 -> System.out.println(Color.PURPLE + "   • It's divisible by " +
                    (secretNumber % 3 == 0 ? "3" : secretNumber % 5 == 0 ? "5" : "none of common factors") + Color.RESET);
        }
        printSeparator("~", 40);
    }

    // Print separator line
    private void printSeparator(String character, int length) {
        System.out.println(Color.CYAN + character.repeat(length) + Color.RESET);
    }

    // Game Summary with improved formatting
    private void printSummary(int attemptsUsed, boolean success) {
        Duration duration = Duration.between(startTime, endTime);
        double accuracy = 1.0 - ((double) attemptsUsed / attempts);
        long seconds = duration.getSeconds();

        System.out.println("\n" + Color.BLUE + "╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║                     📊 GAME SUMMARY                             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝" + Color.RESET);

        System.out.println(Color.YELLOW + "   🕐 Started  : " + startTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + Color.RESET);
        System.out.println(Color.YELLOW + "   🕐 Ended    : " + endTime.format(DateTimeFormatter.ofPattern("HH:mm:ss")) + Color.RESET);
        System.out.println(Color.YELLOW + "   ⏱ Time     : " + seconds + " seconds" + Color.RESET);

        if (success) {
            System.out.println(Color.GREEN + "   ✅ Status   : SUCCESS" + Color.RESET);
            System.out.println(Color.GREEN + "   🎯 Attempts : " + attemptsUsed + "/" + attempts + Color.RESET);
        } else {
            System.out.println(Color.RED + "   ❌ Status   : FAILED" + Color.RESET);
            System.out.println(Color.RED + "   💎 Correct Number: " + secretNumber + Color.RESET);
        }

        // Guess history with visual representation
        System.out.println(Color.CYAN + "\n   📝 Your Guesses:" + Color.RESET);
        System.out.print("   ");
        for (int i = 0; i < guessHistory.size(); i++) {
            int guess = guessHistory.get(i);
            String color = (guess == secretNumber) ? Color.GREEN :
                    (Math.abs(guess - secretNumber) <= 5) ? Color.YELLOW : Color.RED;
            System.out.print(color + guess);
            if (i < guessHistory.size() - 1) System.out.print(" → ");
        }
        System.out.println(Color.RESET);

        // Analytics with better formatting
        System.out.println(Color.CYAN + "\n   📈 Analytics:" + Color.RESET);
        int minGuess = guessHistory.stream().min(Integer::compare).orElse(0);
        int maxGuess = guessHistory.stream().max(Integer::compare).orElse(0);
        double avgGuess = guessHistory.stream().mapToInt(i -> i).average().orElse(0);
        double performance = Math.max(accuracy * 100, 0);

        System.out.println(Color.YELLOW + "   • Lowest Guess   : " + minGuess + Color.RESET);
        System.out.println(Color.YELLOW + "   • Highest Guess  : " + maxGuess + Color.RESET);
        System.out.println(Color.YELLOW + "   • Average Guess  : " + String.format("%.2f", avgGuess) + Color.RESET);
        System.out.println(Color.YELLOW + "   • Performance    : " +
                NumberFormat.getPercentInstance().format(Math.max(accuracy, 0)) + Color.RESET);

        printSeparator("=", 60);

        // Save performance if conditions met
        if (success && performance >= 10.0 && seconds <= 70 && attemptsUsed <= 3) {
            savePerformance(attemptsUsed, performance, seconds);
        }
    }

    // High Score System
    private void updateHighScore(int attemptUsed) {
        try {
            int best = readHighScore();
            if (attemptUsed < best || best == -1) {
                System.out.println(Color.GREEN + "\n   🏆 NEW HIGH SCORE! 🏆" + Color.RESET);
                System.out.println(Color.GREEN + "   Previous: " + (best == -1 ? "None" : best + " attempts") +
                        " → New: " + attemptUsed + " attempts" + Color.RESET);
                writeHighScore(attemptUsed);
            } else {
                System.out.println(Color.YELLOW + "\n   🏅 Current High Score: " + best + " attempts" + Color.RESET);
                System.out.println(Color.YELLOW + "   Your score: " + attemptUsed + " attempts" + Color.RESET);
            }
        } catch (Exception e) {
            System.out.println(Color.RED + "   ⚠ Error accessing high score file." + Color.RESET);
        }
    }

    private int readHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(SCORE_FILE))) {
            return Integer.parseInt(reader.readLine());
        } catch (Exception e) {
            return -1;
        }
    }

    private void writeHighScore(int score) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(SCORE_FILE))) {
            writer.write(String.valueOf(score));
        } catch (IOException e) {
            System.out.println(Color.RED + "   ⚠ Unable to save high score." + Color.RESET);
        }
    }

    private void savePerformance(int score, double performance, long seconds) {
        System.out.print(Color.BLUE + "\n   🎖 Congratulations! You made it to the Hall of Fame!\n" +
                "   Please enter your name: " + Color.RESET);
        String name = SCANNER.nextLine();
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PERFORMANCE_FILE, true))) {
            writer.write(name + "|" + score + "|" + String.format("%.1f", performance) +
                    "|" + seconds + "|" + date + "\n");
            System.out.println(Color.GREEN + "   ✓ Performance saved successfully!" + Color.RESET);
        } catch (IOException e) {
            System.out.println(Color.RED + "   ⚠ Unable to save your performance." + Color.RESET);
        }
    }

    public void displayPerformance() {
        System.out.println("\n" + Color.PURPLE + "╔════════════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                              🏆 HALL OF FAME 🏆                                       ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════════════════════════╝" + Color.RESET);

        try (BufferedReader reader = new BufferedReader(new FileReader(PERFORMANCE_FILE))) {
            List<String> records = new ArrayList<>();
            String line;

            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    records.add(line);
                }
            }

            if (records.isEmpty()) {
                System.out.println(Color.YELLOW + "   📭 No records yet. Be the first to make history!" + Color.RESET);
                return;
            }

            // Display header
            printSeparator("=", 90);
            System.out.printf(Color.PURPLE + "%-25s %-10s %-15s %-15s %-25s\n" + Color.RESET,
                    "Name", "Trial", "Performance", "Time (s)", "Date");
            printSeparator("-", 90);

            // Display records
            for (String record : records) {
                String[] parts = record.split("\\|");
                if (parts.length >= 5) {
                    String performance = parts[2] + "%";
                    System.out.printf(Color.CYAN + "%-25s " + Color.YELLOW + "%-10s " + Color.GREEN + "%-15s " +
                                    Color.BLUE + "%-15s " + Color.RESET + "%-25s\n",
                            parts[0], parts[1], performance, parts[3], parts[4]);
                }
            }

            printSeparator("=", 90);
            System.out.println(Color.GREEN + "\n   Total records: " + records.size() + Color.RESET);

        } catch (FileNotFoundException e) {
            System.out.println(Color.YELLOW + "   📭 No performance records found." + Color.RESET);
        } catch (IOException e) {
            System.out.println(Color.RED + "   ⚠ Error reading performance file." + Color.RESET);
        }
    }
}