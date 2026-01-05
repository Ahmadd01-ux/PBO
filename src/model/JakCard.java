package model;

import java.io.Serializable;

public class JakCard implements Serializable {
    private static final long serialVersionUID = 1L;
    private String cardNumber;
    private double balance;

    public JakCard() {}

    public JakCard(String cardNumber, double balance) {
        this.cardNumber = cardNumber;
        this.balance = balance;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public boolean deduct(double amount) {
        if (balance >= amount) {
            balance -= amount;
            return true;
        }
        return false;
    }

    public void topUp(double amount) {
        if (amount > 0) balance += amount;
    }

    // Alias methods to match UML naming (Indonesian)
    public void topup(double amount) { topUp(amount); }
    public boolean kurangiSaldo(double amount) { return deduct(amount); }
}
