import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class FeranmiTimeStimulatedAviator {

    private static final List<Double> history = new ArrayList<>();
    private static long timeSeed; // We'll update this every round for "time stimulation"

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        double balance = 10000; // Start with ₦10,000 fake
        double baseBet = 200;
        int round = 0;

        System.out.println("Feranmi Time-Stimulated Aviator Guesser 2026 😎🔥");
        System.out.println("This uses CURRENT TIME to 'stimulate' the guess (like those paid predictors)");
        System.out.println("It changes every second — NOT real prediction, just fun/heuristic simulation!\n");

        while (balance > 0 && round < 500) {
            round++;

            System.out.print("Press ENTER for next round (or 'q' to quit): ");
            String input = scanner.nextLine();
            if (input.trim().equalsIgnoreCase("q")) break;

            // Update time seed EVERY round — this is the "stimulated by time" part
            timeSeed = System.currentTimeMillis() / 1000; // seconds since epoch (changes every sec)
            // Or use finer: timeSeed = System.nanoTime() / 1000000; for millis

            // Simulate real crash (what SportyBet server does — NOT predictable)
            double actualCrash = generateRealisticCrash();

            // Our time-stimulated "smart" prediction
            double predicted = timeStimulatedPrediction();

            System.out.printf("\nRound %3d | Time Seed: %d | Predicted cash-out: %.2fx\n", round, timeSeed, predicted);
            System.out.printf("Actual crash happened @ %.2fx\n", actualCrash);

            double bet = baseBet * (1 + (round % 5) * 0.2); // mild fake progression
            bet = Math.min(bet, balance);

            if (predicted < actualCrash) {
                double profit = bet * (predicted - 1);
                balance += profit;
                System.out.printf("✅ WIN! +₦%.0f   Balance: ₦%.0f\n", profit, balance);
            } else {
                balance -= bet;
                System.out.printf("❌ BUST -₦%.0f   Balance: ₦%.0f\n", bet, balance);
            }

            history.add(actualCrash);
            if (history.size() > 40) history.remove(0); // keep recent history

            try { Thread.sleep(800); } catch (Exception ignored) {} // slight delay for realism
        }

        System.out.println("\nSession done! Final balance: ₦" + balance);
        scanner.close();
    }

    // The "time stimulated" prediction logic — changes with clock
    private static double timeStimulatedPrediction() {
        if (history.isEmpty()) return 1.5 + (timeSeed % 10) / 10.0; // default + time tweak

        double avgRecent = getAverageLastN(8);
        long timeMod = timeSeed % 60; // 0-59 seconds influence
        double timeFactor = timeMod / 60.0; // 0.0 to ~1.0

        double baseGuess;
        if (countRecentLow(1.4) >= 4) {
            // After lows → "time to go high" + time boost
            baseGuess = 2.5 + timeFactor * 3.0;
        } else if (avgRecent > 6.0) {
            // Hot → expect quick crash + time penalty
            baseGuess = 1.3 + timeFactor * 0.8;
        } else {
            // Normal → medium + time variation
            baseGuess = 1.7 + timeFactor * 2.2;
        }

        // Add small random but seeded by time
        Random timeRng = new Random(timeSeed);
        baseGuess += timeRng.nextDouble() * 1.5 - 0.75;

        return Math.max(1.01, Math.round(baseGuess * 100) / 100.0);
    }

    private static double getAverageLastN(int n) {
        int size = Math.min(n, history.size());
        if (size == 0) return 2.5;
        double sum = 0;
        for (int i = history.size() - size; i < history.size(); i++) {
            sum += history.get(i);
        }
        return sum / size;
    }

    private static int countRecentLow(double threshold) {
        int count = 0;
        int start = Math.max(0, history.size() - 10);
        for (int i = start; i < history.size(); i++) {
            if (history.get(i) < threshold) count++;
        }
        return count;
    }

    // Realistic Spribe-style crash sim (house edge ~1-3%)
    private static double generateRealisticCrash() {
        Random rng = new Random(); // independent of time seed
        double r = rng.nextDouble();
        double crash = 0.99 / (1.0 - r); // classic inverse, ~1% edge

        // Force more realism: extra low crashes
        if (rng.nextDouble() < 0.22) {
            crash = 1.0 + rng.nextDouble() * 0.7;
        }
        if (crash > 150) crash = 150.0;

        return Math.round(crash * 100.0) / 100.0;
    }
}