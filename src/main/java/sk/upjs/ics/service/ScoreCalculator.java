package sk.upjs.ics.service;

public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    public static int calculate(int reward, int difficulty, int seconds, int hintsCost, boolean alreadySolved) {

        if (alreadySolved) {
            return 0;
        }

        int par = 60 * difficulty;

        double timeFactor = 1.0;

        if (seconds > par) {
            timeFactor = Math.max(0.5,
                    1.0 - 0.5 * (seconds - par) / (2.0 * par));
        }

        int points = (int) Math.round(reward * timeFactor);

        return Math.max(0, points - hintsCost);
    }
}