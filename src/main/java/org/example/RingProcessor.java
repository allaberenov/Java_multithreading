package org.example;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.List;

/**
 * В конструкторе кольцо инициализируется, то есть создаются все узлы и данные на узлах.
 * В методе {@link RingProcessor#startProcessing()} запускается работа кольца - данные начинают
 * обрабатываться по часовой стрелке. Также производится логгирование.
 */
public class RingProcessor {

    private final int nodesAmount;
    private final int dataAmount;
    private List<Node> nodeList;
    private final Logger logger;
    private List<DataPackage> dataPackages;

    public RingProcessor(int nodesAmount, int dataAmount, FileHandler logs) {
        this.nodesAmount = nodesAmount;
        this.dataAmount = dataAmount;
        this.nodeList = new ArrayList<>();
        this.dataPackages = new ArrayList<>();
        logger = Logger.getLogger("ringLogger");
        logger.addHandler(logs);

        init();
    }

    private void init() {
        Counter dataCounter = new Counter(dataAmount);
        for (int i = 0; i < nodesAmount; i++) {
            Node node = new Node(i, dataCounter, logger);
            nodeList.add(node);
            if (i > 0) {
                nodeList.get(i - 1).setNext(node);
            }
        }
        nodeList.get(nodesAmount - 1).setNext(nodeList.get(0));

        int coordinatorId = (int) (Math.random() * nodesAmount);
        nodeList.get((nodesAmount + coordinatorId - 1) % nodesAmount).setNext(nodeList.get((coordinatorId + 1) % nodesAmount));

        for (int i = 0; i < nodesAmount; i++) {
            nodeList.get(i).setCoordinator(nodeList.get(coordinatorId));
        }

        for (int i = 0; i < dataAmount; i++) {
            String data = "Data_" + i;
            int dest = (int) ((Math.random() * nodesAmount * 19.753) % nodesAmount);
            while (dest == coordinatorId) {
                dest = (int) ((Math.random() * nodesAmount * 19.753) % nodesAmount);
            }
            DataPackage dataPackage = new DataPackage(dest, data);
            int distFromCoordinator = (coordinatorId + i) % (nodesAmount - 1) + 1;
            nodeList.get((coordinatorId + distFromCoordinator) % nodesAmount).addData(dataPackage);
            dataPackages.add(dataPackage);
        }
        logger.log(Level.INFO, "Number of nodes: " + nodesAmount);
        logger.info("Coordinator node is number " + coordinatorId);
        for (int i = 0; i < nodesAmount; i++) {
            logger.log(Level.INFO, "Node " + i + " contains " + nodeList.get(i).getBuffer().size() + " data packages");
        }
    }

    public void startProcessing() {
        ExecutorService service = Executors.newCachedThreadPool();
        for (int i = 0; i < nodesAmount; i++)
            service.execute(nodeList.get(i));
        service.shutdown();
    }

    public void countAverageNetworkDelay() {
        DecimalFormat df = new DecimalFormat("#.###");
        Optional<Long> delay = dataPackages.stream().map(it -> (it.getEndTime() - it.getStartTime())).reduce(Long::sum);

        double res = (double) delay.get() / (double) (dataAmount * 1_000_000);
        logger.info("Average network delay is " + df.format(res) + " ms");
    }

    public void countAverageBufferDelay() {
        DecimalFormat df = new DecimalFormat("#.###");
        Optional<Long> delay = dataPackages.stream().map(DataPackage::getTotalBufferTime).reduce(Long::sum);

        double res = (double) delay.get() / (double) (dataAmount * 1_000_000);
        logger.info("Average buffer delay is " + df.format(res) + " ms");
    }
}