package br.com.sonnie.reflexodebolso;

import java.util.Random;

/** Small deterministic helpers that keep round timing rules easy to verify. */
final class ReactionMath {
    static final long MIN_WAIT_MS = 1500L;
    static final long MAX_WAIT_MS = 4500L;

    private ReactionMath() {}

    static long nextWaitMillis(Random random) {
        return MIN_WAIT_MS + random.nextInt((int) (MAX_WAIT_MS - MIN_WAIT_MS + 1));
    }

    static long reactionMillis(long startedAt, long tappedAt) {
        return Math.max(0L, tappedAt - startedAt);
    }

    static int updatedBest(int best, long result) {
        if (result <= 0L || result > Integer.MAX_VALUE) return best;
        return best <= 0 ? (int) result : Math.min(best, (int) result);
    }
}
