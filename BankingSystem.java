

import java.util.ArrayList;
import java.util.Scanner;


interface BankSystem {
    String CURRENCY = "ETB";
    String BANK_NAME = "Bit Bank";
}


class Person {
    protected String name;

    public Person(String name) {
        this.name = name;
    }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }
}


interface Account {
    String getAccountNumber();
    String getAccountHolder();
    double getBalance();
    boolean validatePassword(String inputPassword);
    void deposit(double amount);
    boolean withdraw(double amount);
}


class BaseAccount extends Person implements Account {
    protected String accountNumber;
    protected String password;
    protected double balance;

    public BaseAccount(String accountNumber, String accountHolder, String password) {
        super(accountHolder);
        this.accountNumber = accountNumber;
        this.password = password;
        this.balance = 0.0;
    }

    
    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return getName(); }
    public double getBalance() { return balance; }

  
    public void setAccountHolder(String accountHolder) { setName(accountHolder); }
    public void setPassword(String password) { this.password = password; }

    public boolean validatePassword(String inputPassword) {
        return this.password.equals(inputPassword);
    }

    public void deposit(double amount) {
        this.balance += amount;
    }

    public boolean withdraw(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }
}


class BankManager {
    private ArrayList<Account> accounts = new ArrayList<>();
    private static int nextAccountNumber = 10002133;

    private String generateAccountNumber() {
        return String.valueOf(nextAccountNumber++);
    }

    public Account createAccount(String name, String pass) {
        String accNum = generateAccountNumber();
        Account newAccount = new BaseAccount(accNum, name, pass);
        accounts.add(newAccount);
        return newAccount;
    }

    public Account findAccount(String accNum) {
        for (Account acc : accounts) {
            if (acc.getAccountNumber().equals(accNum)) return acc;
        }
        return null;
    }

    public boolean transfer(Account sender, String receiverAccNum, double amount) {
        Account receiver = findAccount(receiverAccNum);
        if (receiver != null && !receiver.getAccountNumber().equals(sender.getAccountNumber()) && sender.withdraw(amount)) {
            receiver.deposit(amount);
            return true;
        }
        return false;
    }
}


class Validation {
    public static boolean isValidPassword(String pass) {
        return pass.length() == 5 && pass.matches("\\d{5}");
    }
    
    public static boolean isValidAmount(double amount) {
        return amount > 0;
    }
}


public class BankingSystem {
    private static Scanner scanner = new Scanner(System.in);
    private static BankManager bankManager = new BankManager();
    private static Account currentUser = null;

    private static void pause() {
        System.out.println("\nPress Enter to continue...");
        scanner.nextLine();
    }

    private static void clearScreen() {
        System.out.println("\n".repeat(20));
    }

    private static double getPositiveDouble(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                double amount = Double.parseDouble(scanner.nextLine());
                if (Validation.isValidAmount(amount)) return amount;
                System.out.println("Amount must be positive.");
            } catch (Exception e) {
                System.out.println("ERROR: Please enter a valid number.");
            }
        }
    }

    public static void main(String[] args) {
        while (true) {
            clearScreen();
            System.out.println("\n=== " + BankSystem.BANK_NAME + " ===");
            
            if (currentUser == null) {
                System.out.println("1. Create Account");
                System.out.println("2. Login");
                System.out.println("3. Exit");
                System.out.print("Choice: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1": handleCreate(); break;
                    case "2": handleLogin(); break;
                    case "3": System.out.println("Thank you for using our bank!"); System.exit(0);
                    default: System.out.println("Invalid choice!");
                }
            } else {
                System.out.println("---------------------------------");
                System.out.println("WELCOME, " + currentUser.getAccountHolder().toUpperCase());
                System.out.println("ACCOUNT: " + currentUser.getAccountNumber() + " | BALANCE: " + BankSystem.CURRENCY + " " + String.format("%.2f", currentUser.getBalance()));
                System.out.println("\n1. Deposit");
                System.out.println("2. Withdraw");
                System.out.println("3. Transfer");
                System.out.println("4. Logout");
                System.out.print("Choice: ");
                String choice = scanner.nextLine();

                switch (choice) {
                    case "1": handleDeposit(); break;
                    case "2": handleWithdraw(); break;
                    case "3": handleTransfer(); break;
                    case "4": currentUser = null; break;
                    default: System.out.println("Invalid choice!");
                }
            }
        }
    }

    private static void handleCreate() {
        System.out.println("\n=== CREATE ACCOUNT ===");
        System.out.print("Enter Name: ");
        String name = scanner.nextLine();
        
        System.out.print("Set Password (5 digits): ");
        String pass = scanner.nextLine();

        if (!Validation.isValidPassword(pass)) {
            System.out.println("Password must be exactly 5 digits.");
            return;
        }

        Account acc = bankManager.createAccount(name, pass);
        System.out.println("Success! Your Account Number is: " + acc.getAccountNumber());
        pause();
    }

    private static void handleLogin() {
        System.out.println("\n=== LOGIN ===");
        System.out.print("Account Number: ");
        String accNum = scanner.nextLine();
        
        Account acc = bankManager.findAccount(accNum);
        if (acc != null) {
            System.out.print("Password: ");
            if (acc.validatePassword(scanner.nextLine())) {
                currentUser = acc;
                System.out.println("Logged in.");
            } else {
                System.out.println("Wrong password.");
                pause();
            }
        } else {
            System.out.println("Account not found.");
            pause();
        }
    }

    private static void handleDeposit() {
        System.out.println("\n=== DEPOSIT ===");
        double amount = getPositiveDouble("Amount to deposit: ");
        currentUser.deposit(amount);
        System.out.println("Deposit successful!");
        pause();
    }

    private static void handleWithdraw() {
        while (true) {
            System.out.println("\n=== WITHDRAW ===");
            double amount = getPositiveDouble("Amount to withdraw: ");
            if (currentUser.withdraw(amount)) {
                System.out.println("Withdrawal successful.");
                break;
            } else {
                System.out.println("Insufficient funds.");
                System.out.print("Try again? (y/n): ");
                if (!scanner.nextLine().equalsIgnoreCase("y")) break;
            }
        }
        pause();
    }

    private static void handleTransfer() {
        while (true) {
            System.out.println("\n=== TRANSFER ===");
            System.out.print("Enter Target Account Number: ");
            String targetNum = scanner.nextLine();
            
            if (targetNum.equals(currentUser.getAccountNumber())) {
                System.out.println("You cannot transfer money to yourself.");
            } else {
                double amount = getPositiveDouble("Amount to transfer: ");
                if (bankManager.transfer(currentUser, targetNum, amount)) {
                    System.out.println("Transfer Successful.");
                    break;
                } else {
                    System.out.println("Transfer failed. Check account number or balance.");
                }
            }
            
            System.out.print("Try again? (y/n): ");
            if (!scanner.nextLine().equalsIgnoreCase("y")) break;
        }
        pause();
    }
}
