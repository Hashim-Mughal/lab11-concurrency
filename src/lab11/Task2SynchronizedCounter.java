package lab11;

public class Task2SynchronizedCounter {
    private static final class Counter {
        private int value;

        synchronized void increment() {
            value++;
        }

        synchronized int getValue() {
            return value;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Counter counter = new Counter();
        Thread[] workers = new Thread[3];
        for (int index = 0; index < workers.length; index++) {
            workers[index] = new Thread(() -> {
                for (int attempt = 0; attempt < 100; attempt++) {
                    counter.increment();
                }
                System.out.println(Thread.currentThread().getName() + " made 100 increments.");
            }, "Worker " + (index + 1));
            workers[index].start();
        }
        for (Thread worker : workers) {
            worker.join();
        }
        System.out.println("Final counter: " + counter.getValue());
    }
}
