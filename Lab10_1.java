import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

// Нэг файлд бүх хэсгийг оруулсан
public class Lab10_1 {

    // BankAccount класс (энгийн)
    static class BankAccount {
        private int balance = 1000;

        public void deposit(int amount) {
            balance += amount;
            System.out.println("Deposited " + amount + ", Balance: " + balance);
        }

        public void withdraw(int amount) {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("Withdrawn " + amount + ", Balance: " + balance);
            } else {
                System.out.println("Insufficient funds for " + amount);
            }
        }

        public int getBalance() {
            return balance;
        }
    }

    // Synchronized BankAccount
    static class BankAccountSynchronized {
        private int balance = 1000;

        public synchronized void deposit(int amount) {
            balance += amount;
            System.out.println("Deposited " + amount + ", Balance: " + balance);
        }

        public synchronized void withdraw(int amount) {
            if (balance >= amount) {
                balance -= amount;
                System.out.println("Withdrawn " + amount + ", Balance: " + balance);
            } else {
                System.out.println("Insufficient funds for " + amount);
            }
        }

        public int getBalance() {
            return balance;
        }
    }

    // Customer класс
    static class Customer implements Runnable {
        private BankAccount account;
        private BankAccountSynchronized syncAccount;
        private String action;
        private int amount;
        private boolean isSynchronized;

        public Customer(BankAccount account, String action, int amount) {
            this.account = account;
            this.action = action;
            this.amount = amount;
            this.isSynchronized = false;
        }

        public Customer(BankAccountSynchronized syncAccount, String action, int amount, boolean isSynchronized) {
            this.syncAccount = syncAccount;
            this.action = action;
            this.amount = amount;
            this.isSynchronized = true;
        }

        public void run() {
            if (isSynchronized) {
                if (action.equals("deposit")) {
                    syncAccount.deposit(amount);
                } else if (action.equals("withdraw")) {
                    syncAccount.withdraw(amount);
                }
            } else {
                if (action.equals("deposit")) {
                    account.deposit(amount);
                } else if (action.equals("withdraw")) {
                    account.withdraw(amount);
                }
            }
        }
    }

    // Хэсэг 1: Аюултай
    public static void part1() {
        System.out.println("=== Хэсэг 1: Аюултай (Unsafe) ===");
        BankAccount account = new BankAccount();
        Thread[] customers = new Thread[3];
        customers[0] = new Thread(new Customer(account, "deposit", 500));
        customers[1] = new Thread(new Customer(account, "withdraw", 700));
        customers[2] = new Thread(new Customer(account, "withdraw", 600));

        for (Thread t : customers) {
            t.start();
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Final Balance (Unsafe): " + account.getBalance());
    }

    // Хэсэг 2: Синхрончлогдсон
    public static void part2() throws InterruptedException {
        System.out.println("\n=== Хэсэг 2: Синхрончлогдсон (Synchronized) ===");
        BankAccountSynchronized account = new BankAccountSynchronized();
        Thread[] customers = new Thread[3];
        customers[0] = new Thread(new Customer(account, "deposit", 500, true));
        customers[1] = new Thread(new Customer(account, "withdraw", 700, true));
        customers[2] = new Thread(new Customer(account, "withdraw", 600, true));

        for (Thread t : customers) {
            t.start();
        }

        for (Thread t : customers) {
            t.join();
        }

        System.out.println("Final Balance: " + account.getBalance());
    }

    // Хэсэг 3: ExecutorService
    public static void part3() throws InterruptedException {
        System.out.println("\n=== Хэсэг 3: ExecutorService ===");
        BankAccountSynchronized account = new BankAccountSynchronized();
        ExecutorService executor = Executors.newFixedThreadPool(2);

        executor.submit(new Customer(account, "deposit", 500, true));
        executor.submit(new Customer(account, "withdraw", 700, true));
        executor.submit(new Customer(account, "withdraw", 600, true));

        executor.shutdown();
        while (!executor.isTerminated()) {
            Thread.sleep(100);
        }

        System.out.println("Final Balance: " + account.getBalance());
    }

    public static void main(String[] args) throws InterruptedException {
        part1();
        part2();
        part3();
    }
}
