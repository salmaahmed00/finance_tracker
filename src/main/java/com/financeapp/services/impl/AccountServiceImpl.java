package com.financeapp.services.impl;

import com.financeapp.models.Account;
import com.financeapp.services.AccountService;
import com.financeapp.utils.ValidationUtil;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class AccountServiceImpl implements AccountService {
    // Temporary in-memory storage until database integration
    private final ConcurrentHashMap<Long, Account> accounts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Long> defaultAccountsByUser = new ConcurrentHashMap<>();
    private long nextId = 1;

    @Override
    public Account save(Account account) {
        ValidationUtil.validateNotNull(account, "Account cannot be null");
        String validationErrors = ValidationUtil.getValidationErrors(account);
        if (validationErrors != null) {
            throw new IllegalArgumentException(validationErrors);
        }

        if (account.getId() == null) {
            account.setId(nextId++);
        }
        accounts.put(account.getId(), account);

        if (account.isDefault()) {
            defaultAccountsByUser.put(account.getUserId(), account.getId());
        }

        return account;
    }

    @Override
    public Optional<Account> findById(Long id) {
        return Optional.ofNullable(accounts.get(id));
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accounts.values());
    }

    @Override
    public void deleteById(Long id) {
        Account account = accounts.remove(id);
        if (account != null && account.isDefault()) {
            defaultAccountsByUser.remove(account.getUserId());
        }
    }

    @Override
    public boolean existsById(Long id) {
        return accounts.containsKey(id);
    }

    @Override
    public long count() {
        return accounts.size();
    }

    @Override
    public List<Account> findByUserId(Long userId) {
        ValidationUtil.validateNotNull(userId, "User ID cannot be null");
        return accounts.values().stream()
                .filter(account -> userId.equals(account.getUserId()))
                .collect(Collectors.toList());
    }

    @Override
    public Account findDefaultAccount(Long userId) {
        ValidationUtil.validateNotNull(userId, "User ID cannot be null");
        Long defaultAccountId = defaultAccountsByUser.get(userId);
        if (defaultAccountId != null) {
            return accounts.get(defaultAccountId);
        }
        return null;
    }

    @Override
    public void setDefaultAccount(Long accountId) {
        Account account = accounts.get(accountId);
        ValidationUtil.validateNotNull(account, "Account not found");

        // Remove current default for this user
        Account currentDefault = findDefaultAccount(account.getUserId());
        if (currentDefault != null) {
            currentDefault.setDefault(false);
            accounts.put(currentDefault.getId(), currentDefault);
        }

        // Set new default
        account.setDefault(true);
        accounts.put(account.getId(), account);
        defaultAccountsByUser.put(account.getUserId(), account.getId());
    }

    @Override
    public BigDecimal getTotalBalance(Long userId) {
        ValidationUtil.validateNotNull(userId, "User ID cannot be null");
        return findByUserId(userId).stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        ValidationUtil.validateNotNull(fromAccountId, "Source account ID cannot be null");
        ValidationUtil.validateNotNull(toAccountId, "Target account ID cannot be null");
        ValidationUtil.validateNotNull(amount, "Transfer amount cannot be null");

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be positive");
        }

        Account fromAccount = accounts.get(fromAccountId);
        Account toAccount = accounts.get(toAccountId);

        ValidationUtil.validateNotNull(fromAccount, "Source account not found");
        ValidationUtil.validateNotNull(toAccount, "Target account not found");

        if (fromAccount.getBalance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient funds");
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(amount));
        toAccount.setBalance(toAccount.getBalance().add(amount));

        accounts.put(fromAccountId, fromAccount);
        accounts.put(toAccountId, toAccount);
    }

    @Override
    public List<Account> getActiveAccounts(Long userId) {
        return findByUserId(userId).stream()
                .filter(account -> !account.isDefault()) // Assuming non-default accounts are active
                .collect(Collectors.toList());
    }

    @Override
    public void deactivateAccount(Long accountId) {
        Account account = accounts.get(accountId);
        ValidationUtil.validateNotNull(account, "Account not found");

        if (account.isDefault()) {
            throw new IllegalStateException("Cannot deactivate default account");
        }

        // In a real implementation, we would set an active flag
        // For now, we'll just remove it from the map
        accounts.remove(accountId);
    }

    @Override
    public void reactivateAccount(Long accountId) {
        // This would typically restore a deactivated account
        // For now, it's a no-op since we don't track deactivated accounts
    }
}