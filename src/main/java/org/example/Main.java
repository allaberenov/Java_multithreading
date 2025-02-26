package org.example;

import java.io.IOException;
import java.util.logging.FileHandler;

public class Main {
    public static void main(String[] args) {
        FileHandler fileHandler = null;
        try {
            fileHandler = new FileHandler("artifacts/logsRing.txt");
        } catch (IOException e) {
            e.printStackTrace();
        }
        RingProcessor processor = new RingProcessor(10, 100, fileHandler);
        processor.startProcessing();
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            System.out.println("Interrupted!");
        }
        processor.countAverageNetworkDelay();
        processor.countAverageBufferDelay();
    }
}