package br.com.sonnie.reflexodebolso;

import java.util.Random;

public final class ReactionMathChecks {
    public static void main(String[] args) {
        Random random = new Random(3401L);
        for (int i = 0; i < 10000; i++) {
            long wait = ReactionMath.nextWaitMillis(random);
            check(wait >= 1500L && wait <= 4500L, "random wait outside range: " + wait);
        }
        check(ReactionMath.reactionMillis(1000L, 1234L) == 234L, "elapsed time calculation");
        check(ReactionMath.reactionMillis(1234L, 1000L) == 0L, "negative elapsed time clamp");
        check(ReactionMath.updatedBest(0, 234L) == 234, "first best score");
        check(ReactionMath.updatedBest(234, 235L) == 234, "best score retained");
        check(ReactionMath.updatedBest(234, 120L) == 120, "faster score replaces best");
        check(ReactionMath.updatedBest(234, 0L) == 234, "invalid zero score ignored");
        System.out.println("PASS: 10,000 randomized delays and timing/record rules.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
