package com.walletapp.finance.domain.usecase

import com.walletapp.finance.data.local.entity.AccountEntity
import com.walletapp.finance.data.local.entity.TransactionEntity
import com.walletapp.finance.domain.model.AccountType
import com.walletapp.finance.domain.model.TransactionType.*

/**
 * Pure, side-effect-free financial math. Balances are derived, so editing or deleting
 * a transaction can never leave a stale number.
 *
 * Rules:
 *  - INCOME adds to its account; EXPENSE subtracts.
 *  - TRANSFER moves money between accounts; it is NOT income or expense.
 *  - SAVINGS_* never change an account balance: savings are an allocation of existing money.
 *  - Grand total = sum of account balances. Savings is shown "of which", never added on top.
 */
object BalanceCalculator {

    private fun live(txs: List<TransactionEntity>) = txs.filter { it.deletedAt == null }

    fun accountBalance(account: AccountEntity, txs: List<TransactionEntity>): Long {
        var b = account.openingBalance
        for (t in live(txs)) when (t.type) {
            INCOME -> if (t.accountId == account.id) b += t.amount
            EXPENSE -> if (t.accountId == account.id) b -= t.amount
            TRANSFER -> {
                if (t.fromAccountId == account.id) b -= t.amount
                if (t.toAccountId == account.id) b += t.amount
            }
            SAVINGS_ALLOC, SAVINGS_WITHDRAW -> Unit
        }
        return b
    }

    /** Money flowing in (income + incoming transfers). */
    fun totalDeposits(account: AccountEntity, txs: List<TransactionEntity>): Long = live(txs).sumOf {
        when {
            it.type == INCOME && it.accountId == account.id -> it.amount
            it.type == TRANSFER && it.toAccountId == account.id -> it.amount
            else -> 0L
        }
    }

    /** Money flowing out (expenses + outgoing transfers). */
    fun totalWithdrawals(account: AccountEntity, txs: List<TransactionEntity>): Long = live(txs).sumOf {
        when {
            it.type == EXPENSE && it.accountId == account.id -> it.amount
            it.type == TRANSFER && it.fromAccountId == account.id -> it.amount
            else -> 0L
        }
    }

    fun totalBalance(accounts: List<AccountEntity>, txs: List<TransactionEntity>, type: AccountType? = null): Long =
        accounts.filter { it.deletedAt == null && !it.isArchived && (type == null || it.type == type) }
            .sumOf { accountBalance(it, txs) }

    /** Net money allocated to savings (optionally for one goal). */
    fun totalSavings(txs: List<TransactionEntity>, goalId: String? = null): Long = live(txs)
        .filter { goalId == null || it.goalId == goalId }
        .sumOf {
            when (it.type) {
                SAVINGS_ALLOC -> it.amount
                SAVINGS_WITHDRAW -> -it.amount
                else -> 0L
            }
        }

    /** Money not earmarked for savings. */
    fun freeToSpend(accounts: List<AccountEntity>, txs: List<TransactionEntity>): Long =
        totalBalance(accounts, txs) - totalSavings(txs)

    /** Income in [fromInclusive, toExclusive). Transfers and savings are excluded. */
    fun income(txs: List<TransactionEntity>, fromInclusive: Long, toExclusive: Long): Long =
        live(txs).filter { it.type == INCOME && it.date >= fromInclusive && it.date < toExclusive }.sumOf { it.amount }

    fun expense(txs: List<TransactionEntity>, fromInclusive: Long, toExclusive: Long): Long =
        live(txs).filter { it.type == EXPENSE && it.date >= fromInclusive && it.date < toExclusive }.sumOf { it.amount }
}
