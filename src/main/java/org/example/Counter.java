package org.example;

import java.util.concurrent.atomic.AtomicInteger;

public class Counter {
    private final AtomicInteger counter;
    private final int amountData;

    public Counter(int amountData) {
        this.counter = new AtomicInteger(0);
        this.amountData = amountData;
    }

    public void incrementCounter() {
        counter.incrementAndGet();
    }

    public boolean isAllDataReceived() {
        return counter.get() == amountData;
    }
}
