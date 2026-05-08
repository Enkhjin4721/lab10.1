// Хэсэг 1: Аюултай Банкны Данс (синхрончлолгүй)
class BankAccount {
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

// Customer класс
class Customer implements Runnable {
    private BankAccount account;
    private String action;
    private int amount;

    public Customer(BankAccount account, String action, int amount) {
        this.account = account;
        this.action = action;
        this.amount = amount;
    }

    public void run() {
        if (action.equals("deposit")) {
            account.deposit(amount);
        } else if (action.equals("withdraw")) {
            account.withdraw(amount);
        }
    }
}

// Хэсэг 1-ийн main
public class BankSimulationUnsafe {
    public static void main(String[] args) {
        BankAccount account = new BankAccount();
        Thread[] customers = new Thread[3];
        customers[0] = new Thread(new Customer(account, "deposit", 500));
        customers[1] = new Thread(new Customer(account, "withdraw", 700));
        customers[2] = new Thread(new Customer(account, "withdraw", 600));

        for (Thread t : customers) {
            t.start();
        }

        // Бүх урсгал дуусахыг хүлээхгүй, уралдааны нөхцөл үзүүлнэ
        try {
            Thread.sleep(1000); // Бага зэрэг хүлээх
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Final Balance (Unsafe): " + account.getBalance());
    }
}
