package org.example;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Node implements Runnable {
    private final int nodeId;
    private Node next;
    private final BlockingQueue<DataPackage> bufferQueue;
    private List<DataPackage> allData;
    private Counter dataCounter;
    private Logger logger;
    private Node coordinator;

    Node(int nodeId, Counter dataCounter, Logger logger) {
        this.nodeId = nodeId;
        this.dataCounter = dataCounter;
        this.logger = logger;
        allData = new ArrayList<>();
        bufferQueue = new LinkedBlockingQueue<>();
    }

    public void addData(DataPackage dataPackage) {
        try {
            bufferQueue.put(dataPackage);
            dataPackage.setBufferStart(System.nanoTime());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public List<DataPackage> getData() {
        return allData;
    }

    public BlockingQueue<DataPackage> getBuffer() {
        return bufferQueue;
    }

    public void setNext(Node next) {
        this.next = next;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setCoordinator(Node coordinator) {
        this.coordinator = coordinator;
    }

    public void writeData(DataPackage data) {
        logger.info(data.getData() + " written to node " + nodeId);
        data.setEndTime(System.nanoTime());
        allData.add(data);
    }

    /**
     * Начало работы узла. То есть из Node.bufferQueue берётся пакет с данными
     * и отправляется на обработку, после чего передаётся следующему узлу.
     * Тут заключена логика, согласно которой обрабатываться может только 3 пакета данных одновременно.
     */
    @Override
    public void run() {
        while (!dataCounter.isAllDataReceived()) {
            try {
                int packages = bufferQueue.size();
                if (packages > 0 && packages <= 3) {
                    DataPackage data = bufferQueue.take();
                    processData(data);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void processData(DataPackage data) {
        data.addTotalBufferTime(System.nanoTime() - data.getBufferStart());
        try {
            Thread.sleep(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (data.getDestinationNode() == this.nodeId) {
            long received = System.nanoTime();
            logger.log(Level.INFO, "Data received on node " + nodeId +
                    ". Time taken: " + (received - data.getStartTime()) / 1_000_000 + " ms");
            coordinator.writeData(data);
            dataCounter.incrementCounter();
        } else {
            next.addData(data);
            logger.log(Level.INFO, data.getData() + " sent from "
                    + nodeId + " to " + next.getNodeId());
        }
    }
}
