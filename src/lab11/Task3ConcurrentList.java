package lab11;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Phaser;

public class Task3ConcurrentList {
    private static final int ROUNDS = 3;

    public static void main(String[] args) throws InterruptedException {
        CopyOnWriteArrayList<String> sharedList = new CopyOnWriteArrayList<>();
        Phaser rounds = new Phaser(3);
        Thread firstWriter = writer("A", sharedList, rounds);
        Thread secondWriter = writer("B", sharedList, rounds);
        Thread reader = new Thread(() -> {
            for (int round = 1; round <= ROUNDS; round++) {
                rounds.arriveAndAwaitAdvance();
                String snapshot = String.join(", ", sharedList);
                System.out.printf("Reader, round %d: [%s]%n", round, snapshot);
            }
        }, "Reader");

        firstWriter.start();
        secondWriter.start();
        reader.start();
        firstWriter.join();
        secondWriter.join();
        reader.join();
        System.out.println("Final list (" + sharedList.size() + " entries): " + sharedList);
    }

    private static Thread writer(String name, CopyOnWriteArrayList<String> sharedList,
                                 Phaser rounds) {
        return new Thread(() -> {
            for (int round = 1; round <= ROUNDS; round++) {
                rounds.arriveAndAwaitAdvance();
                String value = name + round;
                sharedList.add(value);
                System.out.println("Writer " + name + " added " + value);
            }
        }, "Writer " + name);
    }
}
