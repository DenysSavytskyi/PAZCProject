package sk.upjs.ics.service;

/** Points for a solved challenge. Pure function - no DB, no UI, easy to unit-test. */
public final class ScoreCalculator {

    private ScoreCalculator() {
    }

    /** Time (seconds) that earns the full reward: 60 s per difficulty level. */
    public static int parSeconds(int difficulty) {
        return 60 * Math.max(1, difficulty);
    }

    /**
     * Full reward when solved within par time; then it falls linearly down to 50 % at 3 x par and stays there.
     * Cost of the opened hints is subtracted; the result is never negative.
     * A challenge the user has already solved before gives no points (anti-farming).
     */
    public static int calculate(int reward, int difficulty, int seconds, int hintsCost, boolean alreadySolved) {
        if (alreadySolved) {
            return 0;
        }
        int par = parSeconds(difficulty);
        double factor = seconds <= par
                ? 1.0
                : Math.max(0.5, 1.0 - 0.5 * (seconds - par) / (2.0 * par));
        long points = Math.round(reward * factor) - hintsCost;
        return (int) Math.max(0, points);
    }
}
