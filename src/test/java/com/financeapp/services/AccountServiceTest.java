package com.financeapp.services;

import com.financeapp.models.Account;
import com.financeapp.services.impl.AccountServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {
    private AccountService accountService;
    private Account testAccount;
    private static final Long TEST_USER_ID = 1L;

    @BeforeEach
    void setUp() {
        accountService = new AccountServiceImpl();
        testAccount = new Account("Test Account", BigDecimal.valueOf(1000), "Test Description");
        testAccount.setUserId(TEST_USER_ID);
    }

    @Test
    void saveNewAccount() {
        Account saved = accountService.save(testAccount);
        assertNotNull(saved.getId());
        assertEquals("Test Account", saved.getName());
        assertEquals(BigDecimal.valueOf(1000), saved.getBalance());
    }

    @Test
    void findById() {
        Account saved = accountService.save(testAccount);
        assertTrue(accountService.findById(saved.getId()).isPresent());
    }

    @Test
    void findByUserId() {
        accountService.save(testAccount);

        Account anotherAccount = new Account("Another Account", BigDecimal.valueOf(2000), "Another Description");
        anotherAccount.setUserId(TEST_USER_ID);
        accountService.save(anotherAccount);

        List<Account> userAccounts = accountService.findByUserId(TEST_USER_ID);
        assertEquals(2, userAccounts.size());
    }

    @Test
    void setDefaultAccount() {
        Account saved = accountService.save(testAccount);
        accountService.setDefaultAccount(saved.getId());

        Account defaultAccount = accountService.findDefaultAccount(TEST_USER_ID);
        assertNotNull(defaultAccount);
        assertEquals(saved.getId(), defaultAccount.getId());
    }

    @Test
    void getTotalBalance() {
        accountService.save(testAccount);

        Account secondAccount = new Account("Second Account", BigDecimal.valueOf(2000), "Second Description");
        secondAccount.setUserId(TEST_USER_ID);
        accountService.save(secondAccount);

        BigDecimal totalBalance = accountService.getTotalBalance(TEST_USER_ID);
        assertEquals(BigDecimal.valueOf(3000), totalBalance);
    }

    @Test
    void transfer() {
        Account fromAccount = accountService.save(testAccount);

        final Account toAccount = accountService.save(
                new Account("To Account", BigDecimal.valueOf(500), "Transfer Test") {
                    {
                        setUserId(TEST_USER_ID);
                    }
                });

        accountService.transfer(fromAccount.getId(), toAccount.getId(), BigDecimal.valueOf(300));

        assertEquals(BigDecimal.valueOf(700), accountService.findById(fromAccount.getId()).get().getBalance());
        assertEquals(BigDecimal.valueOf(800), accountService.findById(toAccount.getId()).get().getBalance());
    }

    @Test
    void transferInsufficientFunds() {
        Account fromAccount = accountService.save(testAccount);

        final Account toAccount = accountService.save(
                new Account("To Account", BigDecimal.ZERO, "Transfer Test") {
                    {
                        setUserId(TEST_USER_ID);
                    }
                });

        assertThrows(IllegalStateException.class,
                () -> accountService.transfer(fromAccount.getId(), toAccount.getId(), BigDecimal.valueOf(2000)));
    }

    @Test
    void deactivateAccount() {
        Account saved = accountService.save(testAccount);
        accountService.deactivateAccount(saved.getId());
        assertTrue(accountService.findById(saved.getId()).isEmpty());
    }

    @Test
    void deactivateDefaultAccount() {
        Account saved = accountService.save(testAccount);
        accountService.setDefaultAccount(saved.getId());

        assertThrows(IllegalStateException.class, () -> accountService.deactivateAccount(saved.getId()));
    }

    @Test
    void getActiveAccounts() {
        Account defaultAccount = accountService.save(testAccount);
        accountService.setDefaultAccount(defaultAccount.getId());

        Account activeAccount = new Account("Active Account", BigDecimal.valueOf(500), "Active");
        activeAccount.setUserId(TEST_USER_ID);
        accountService.save(activeAccount);

        List<Account> activeAccounts = accountService.getActiveAccounts(TEST_USER_ID);
        assertEquals(1, activeAccounts.size());
        assertEquals("Active Account", activeAccounts.get(0).getName());
    }
}