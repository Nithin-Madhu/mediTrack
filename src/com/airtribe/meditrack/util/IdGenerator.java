package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import java.util.concurrent.atomic.AtomicInteger;

public final class IdGenerator {

    private static final AtomicInteger counter = new AtomicInteger();

    static {
        counter.set(Constants.ID_START);
    }

    private IdGenerator() { }

    public static int nextId() {
        return counter.incrementAndGet();
    }

    public static void advanceTo(int existingId) {
        counter.accumulateAndGet(existingId, Math::max);
    }
}