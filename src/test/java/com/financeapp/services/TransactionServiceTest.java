package com.financeapp.services;

import com.financeapp.enums.CategoryType;
import com.financeapp.enums.TransactionType;
import com.financeapp.models.Transaction;
import com.financeapp.services.impl.TransactionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest {
        private static final Logger logger = LoggerFactory.getLogger(TransactionServiceTest.class);
        private TransactionService transactionService;
        private Transaction testTransaction;
        private static final Long TEST_USER_ID = 1L;
        private static final Long TEST_ACCOUNT_ID = 1L;
        private static final LocalDateTime NOW = LocalDateTime.now();

        @BeforeEach
        void setUp() {
                // Remove shared setup
        }

        @Test
        void addTransactionTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running addTransactionTest");
                boolean result = transactionService.addTransaction("test_user", BigDecimal.valueOf(50),
                                TransactionType.EXPENSE, CategoryType.FOOD, "Test Transaction");
                assertTrue(result);
        }

        @Test
        void getUserTransactionsTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running getUserTransactionsTest");
                List<Transaction> transactions = transactionService.getUserTransactions("test_user");
                assertNotNull(transactions);
        }

        @Test
        void deleteTransactionTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running deleteTransactionTest");
                boolean result = transactionService.deleteTransaction("test_user", 1L);
                assertTrue(result);
        }

        @Test
        void getTransactionsByDateRangeTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running getTransactionsByDateRangeTest");
                List<Transaction> transactions = transactionService.getTransactionsByDateRange("test_user",
                                NOW.minusDays(10), NOW);
                assertNotNull(transactions);
        }

        @Test
        void calculateBalanceTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running calculateBalanceTest");
                BigDecimal balance = transactionService.calculateBalance("test_user");
                assertNotNull(balance);
        }

        @Test
        void calculateIncomeForPeriodTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running calculateIncomeForPeriodTest");
                BigDecimal income = transactionService.calculateIncomeForPeriod("test_user", NOW.minusDays(10), NOW);
                assertNotNull(income);
        }

        @Test
        void calculateExpensesForPeriodTest() {
                transactionService = new TransactionServiceImpl();
                logger.debug("Running calculateExpensesForPeriodTest");
                BigDecimal expenses = transactionService.calculateExpensesForPeriod("test_user", NOW.minusDays(10),
                                NOW);
                assertNotNull(expenses);
        }
}