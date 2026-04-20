package bank.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BankServiceTest {

    @Test
    void depositIncreasesBalance() {
        BankService bank = new BankService();
        bank.createAccount("Kid");

        bank.deposit(50);

        assertEquals(50, bank.getAccount().getBalance());
    }

    @Test
    void withdrawReducesBalance() {
        BankService bank = new BankService();
        bank.createAccount("Kid");

        bank.deposit(100);
        bank.withdraw(40);

        assertEquals(60, bank.getAccount().getBalance());
    }
}