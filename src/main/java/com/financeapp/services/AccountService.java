package com.financeapp.services;

import com.financeapp.models.Account;
import java.math.BigDecimal;
import java.util.List;

public interface AccountService extends CrudService<Account, Long> {
    List<Account> findByUserId(Long userId);

    Account findDefaultAccount(Long userId);

    void setDefaultAccount(Long accountId);

    BigDecimal getTotalBalance(Long userId);

    void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount);

    List<Account> getActiveAccounts(Long userId);

    void deactivateAccount(Long accountId);

    void reactivateAccount(Long accountId);
}