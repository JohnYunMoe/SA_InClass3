package com.softwareanalytics.bank;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for BankAccount (~70% coverage).
 * Intentionally leaves some paths uncovered for Software Analytics course exercise.
 */
@DisplayName("BankAccount Tests")
class BankAccountTest {

    private BankAccount account;

    @BeforeEach
    void setUp() {
        account = new BankAccount("Alice", 100.0);
    }

    @Nested
    @DisplayName("Constructor")
    class ConstructorTests {

        @Test
        @DisplayName("valid arguments: asserts owner, balance, and isFrozen")
        void constructorWithValidArguments() {
            BankAccount acc = new BankAccount("Bob", 250.50);

            assertEquals("Bob", acc.getOwner());
            assertEquals(250.50, acc.getBalance());
            assertFalse(acc.isFrozen());
        }

        @Test
        @DisplayName("null owner: throws IllegalArgumentException")
        void constructorNullOwner() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount(null, 100.0)
            );
            assertEquals("owner cannot be null", ex.getMessage());
        }

        @Test
        @DisplayName("blank owner: throws IllegalArgumentException")
        void constructorBlankOwner() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("   ", 100.0)
            );
            assertEquals("owner cannot be blank", ex.getMessage());
        }

        @Test
        @DisplayName("negative initial balance: throws IllegalArgumentException")
        void constructorNegativeBalance() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> new BankAccount("Alice", -50.0)
            );
            assertEquals("initial balance cannot be negative", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("deposit")
    class DepositTests {

        @Test
        @DisplayName("happy path: exact balance after deposit")
        void depositHappyPath() {
            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

        @Test
        @DisplayName("multiple times: exact cumulative balance")
        void depositMultipleTimes() {
            account.deposit(25.0);
            account.deposit(75.0);
            account.deposit(10.0);

            assertEquals(210.0, account.getBalance());
        }

        @Test
        @DisplayName("zero amount: throws IllegalArgumentException")
        void depositZeroAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.deposit(0.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("negative amount: throws IllegalArgumentException")
        void depositNegativeAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.deposit(-20.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("frozen account: throws IllegalStateException")
        void depositToFrozenAccount() {
            account.freeze();

            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.deposit(50.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("withdraw")
    class WithdrawTests {

        @Test
        @DisplayName("happy path: exact balance after withdrawal")
        void withdrawHappyPath() {
            account.withdraw(30.0);

            assertEquals(70.0, account.getBalance());
        }

        @Test
        @DisplayName("exact balance to zero")
        void withdrawExactBalanceToZero() {
            account.withdraw(100.0);

            assertEquals(0.0, account.getBalance());
        }

        @Test
        @DisplayName("insufficient funds: throws IllegalArgumentException")
        void withdrawInsufficientFunds() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(150.0)
            );
            assertEquals("insufficient funds", ex.getMessage());
        }

        @Test
        @DisplayName("negative amount: throws IllegalArgumentException")
        void withdrawNegativeAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(-10.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("zero amount: throws IllegalArgumentException")
        void withdrawZeroAmount() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.withdraw(0.0)
            );
            assertEquals("amount must be positive", ex.getMessage());
        }

        @Test
        @DisplayName("frozen account: throws IllegalStateException")
        void withdrawFromFrozenAccount() {
            account.freeze();

            IllegalStateException ex = assertThrows(
                    IllegalStateException.class,
                    () -> account.withdraw(10.0)
            );
            assertEquals("account is frozen", ex.getMessage());
        }
    }

    @Nested
    @DisplayName("freeze and unfreeze")
    class FreezeTests {

        @Test
        @DisplayName("freeze: isFrozen returns true")
        void freezeAccount() {
            account.freeze();

            assertTrue(account.isFrozen());
        }

        @Test
        @DisplayName("unfreeze: isFrozen returns false after freeze")
        void unfreezeAccount() {
            account.freeze();
            account.unfreeze();

            assertFalse(account.isFrozen());
        }

        @Test
        @DisplayName("unfreeze: allows deposit again")
        void unfreezeAllowsDeposit() {
            account.freeze();
            account.unfreeze();
            account.deposit(50.0);

            assertEquals(150.0, account.getBalance());
        }

        @Test
        @DisplayName("unfreeze: allows withdraw again")
        void unfreezeAllowsWithdraw() {
            account.freeze();
            account.unfreeze();
            account.withdraw(30.0);

            assertEquals(70.0, account.getBalance());
        }
    }

    @Nested
    @DisplayName("transfer")
    class TransferTests {

        private BankAccount target;

        @BeforeEach
        void setUpTarget() {
            target = new BankAccount("Bob", 50.0);
        }

        @Test
        @DisplayName("happy path: balances updated correctly")
        void transferHappyPath() {
            account.transfer(target, 40.0);

            assertEquals(60.0, account.getBalance());
            assertEquals(90.0, target.getBalance());
        }

        @Test
        @DisplayName("null target: throws IllegalArgumentException")
        void transferNullTarget() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(null, 40.0)
            );
            assertEquals("target cannot be null", ex.getMessage());
        }

        @Test
        @DisplayName("self transfer: throws IllegalArgumentException")
        void transferToSelf() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(account, 40.0)
            );
            assertEquals("cannot transfer to self", ex.getMessage());
        }

        @Test
        @DisplayName("insufficient funds: throws IllegalArgumentException")
        void transferInsufficientFunds() {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> account.transfer(target, 999.0)
            );
        }
    }

    @Nested
    @DisplayName("applyMonthlyInterest")
    class InterestTests {

        @Test
        @DisplayName("positive rate: balance increases correctly")
        void applyInterestPositiveRate() {
            BankAccount acc = new BankAccount("Alice", 1200.0);
            acc.applyMonthlyInterest(12.0);

            assertEquals(1212.0, acc.getBalance(), 0.001);
        }

        @Test
        @DisplayName("zero rate: balance unchanged")
        void applyInterestZeroRate() {
            account.applyMonthlyInterest(0.0);

            assertEquals(100.0, account.getBalance());
        }

        @Test
        @DisplayName("zero balance: balance stays zero")
        void applyInterestZeroBalance() {
            BankAccount acc = new BankAccount("Alice", 0.0);
            acc.applyMonthlyInterest(10.0);

            assertEquals(0.0, acc.getBalance());
        }

        @Test
        @DisplayName("negative rate: throws IllegalArgumentException")
        void applyNegativeInterestRate() {
            IllegalArgumentException ex = assertThrows(
                    IllegalArgumentException.class,
                    () -> account.applyMonthlyInterest(-5.0)
            );
            assertEquals("rate cannot be negative", ex.getMessage());
        }
    }
}
