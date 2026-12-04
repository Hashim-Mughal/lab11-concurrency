package lab11;

public class Task1Multithreading {
    public static void main(String[] args) throws InterruptedException {
        Thread numbers = new Thread(() -> {
            for (int number = 1; number <= 10; number++) {
                System.out.println("Number: " + number);
            }
        }, "Numbers");

        Thread squares = new Thread(() -> {
            for (int number = 1; number <= 10; number++) {
                System.out.println("Square of " + number + ": " + number * number);
            }
        }, "Squares");

        numbers.start();
        squares.start();
        numbers.join();
        squares.join();
    }
}
