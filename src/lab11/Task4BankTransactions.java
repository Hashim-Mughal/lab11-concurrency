package lab11;

import java.util.concurrent.ThreadLocalRandom;

public class Task4BankTransactions {
    private static final int OPENING_BALANCE = 100;

    private static final class BankAccount {
        private int balance = OPENING_BALANCE;

        synchronized void deposit(String client, int amount) {
            balance += amount;
            System.out.printf("%s deposited %d. Balance: %d%n", client, amount, balance);
        }

        synchronized boolean withdraw(String client, int amount) {
            if (amount > balance) {
                System.out.printf("%s could not withdraw %d. Balance: %d%n", client, amount, balance);
                return false;
            }
            balance -= amount;
            System.out.printf("%s withdrew %d. Balance: %d%n", client, amount, balance);
            return true;
        }

        synchronized int getBalance() {
            return balance;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        BankAccount account = new BankAccount();
        Thread[] clients = new Thread[3];
        int[] netChanges = new int[clients.length];
        System.out.println("Opening balance: " + OPENING_BALANCE);

        for (int index = 0; index < clients.length; index++) {
            int clientIndex = index;
            String name = "Client " + (index + 1);
            clients[index] = new Thread(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int transaction = 0; transaction < 4; transaction++) {
                    int amount = random.nextInt(10, 71);
                    if (random.nextBoolean()) {
                        account.deposit(name, amount);
                        netChanges[clientIndex] += amount;
                    } else if (account.withdraw(name, amount)) {
                        netChanges[clientIndex] -= amount;
                    }
                }
            }, name);
            clients[index].start();
        }

        for (Thread client : clients) {
            client.join();
        }
        int expectedBalance = OPENING_BALANCE;
        for (int netChange : netChanges) {
            expectedBalance += netChange;
        }
        System.out.println("Final balance: " + account.getBalance());
        System.out.println("Expected balance from completed transactions: " + expectedBalance);
        if (account.getBalance() != expectedBalance) {
            throw new IllegalStateException("The ending balance does not match the transactions.");
        }
    }
}
