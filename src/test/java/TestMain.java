import org.example.RingProcessor;

import org.junit.Before;
import org.junit.Test;

import java.io.IOException;
import java.util.logging.FileHandler;

public class TestMain {
    FileHandler fileHandler = null;
    @Before
    public void init() {
        try {
            fileHandler = new FileHandler("artifacts/testRing.txt");
        } catch (
                IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void simpleTest() {
        RingProcessor processor = new RingProcessor(6, 3, fileHandler);
        processor.startProcessing();
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        processor.countAverageNetworkDelay();
        processor.countAverageBufferDelay();
    }

    @Test
    public void middleTest() {
        RingProcessor processor = new RingProcessor(10, 77, fileHandler);
        processor.startProcessing();
        try {
            Thread.sleep(7000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        processor.countAverageNetworkDelay();
        processor.countAverageBufferDelay();
    }

    @Test
    public void bigTest() {
        RingProcessor processor = new RingProcessor(14, 255, fileHandler);
        processor.startProcessing();
        try {
            Thread.sleep(12000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        processor.countAverageNetworkDelay();
        processor.countAverageBufferDelay();
    }
}