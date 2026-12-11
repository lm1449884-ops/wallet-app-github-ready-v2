package com.walletapp.finance.domain

import com.walletapp.finance.data.local.entity.AccountEntity
import com.walletapp.finance.data.local.entity.TransactionEntity
import com.walletapp.finance.domain.model.AccountType
import com.walletapp.finance.domain.model.TransactionType
import com.walletapp.finance.domain.usecase.BalanceCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class BalanceCalculatorTest {
    private val bank = AccountEntity("bank", AccountType.BANK, "Main", openingBalance = 100_000, createdAt = 0, updatedAt = 0)
    private val cash = AccountEntity("cash", AccountType.CASH, "Wallet", openingBalance = 10_000, createdAt = 0, updatedAt = 0)
    private val accounts = listOf(bank, cash)

    private fun tx(
        id: String, type: TransactionType, amount: Long, date: Long = 1_000,
        account: String? = null, from: String? = null, to: String? = null, goal: String? = null,
        deletedAt: Long? = null,
    ) = TransactionEntity(id, type, amount, date, account, from, to, null, goal, createdAt = 0, updatedAt = 0, deletedAt = deletedAt)

    @Test fun incomeAndExpenseUpdateAccountBalance() {
        val txs = listOf(tx("1", TransactionType.INCOME, 50_000, account = "bank"), tx("2", TransactionType.EXPENSE, 20_000, account = "bank"))
        assertEquals(130_000, BalanceCalculator.accountBalance(bank, txs))
    }

    @Test fun transferMovesMoneyButKeepsGrandTotalAndIsNotIncomeOrExpense() {
        val txs = listOf(tx("1", TransactionType.TRANSFER, 30_000, from = "bank", to = "cash"))
        assertEquals(70_000, BalanceCalculator.accountBalance(bank, txs))
        assertEquals(40_000, BalanceCalculator.accountBalance(cash, txs))
        assertEquals(110_000, BalanceCalculator.totalBalance(accounts, txs))
        assertEquals(0, BalanceCalculator.income(txs, 0, Long.MAX_VALUE))
        assertEquals(0, BalanceCalculator.expense(txs, 0, Long.MAX_VALUE))
    }

    @Test fun savingsAreAllocationNotIncomeAndDoNotChangeGrandTotal() {
        val txs = listOf(tx("1", TransactionType.SAVINGS_ALLOC, 40_000, goal = "g"), tx("2", TransactionType.SAVINGS_WITHDRAW, 10_000, goal = "g"))
        assertEquals(30_000, BalanceCalculator.totalSavings(txs))
        assertEquals(110_000, BalanceCalculator.totalBalance(accounts, txs))
        assertEquals(80_000, BalanceCalculator.freeToSpend(accounts, txs))
        assertEquals(0, BalanceCalculator.income(txs, 0, Long.MAX_VALUE))
    }

    @Test fun editingAmountRecalculatesBalance() {
        val before = listOf(tx("1", TransactionType.EXPENSE, 20_000, account = "cash"))
        val after = listOf(before[0].copy(amount = 5_000))
        assertEquals(-10_000, BalanceCalculator.accountBalance(cash, before))
        assertEquals(5_000, BalanceCalculator.accountBalance(cash, after))
    }

    @Test fun softDeletedTransactionsAreIgnored() {
        val txs = listOf(tx("1", TransactionType.EXPENSE, 20_000, account = "bank", deletedAt = 5))
        assertEquals(100_000, BalanceCalculator.accountBalance(bank, txs))
    }

    @Test fun depositsAndWithdrawalsIncludeTransfers() {
        val txs = listOf(
            tx("1", TransactionType.INCOME, 10_000, account = "bank"),
            tx("2", TransactionType.TRANSFER, 4_000, from = "cash", to = "bank"),
            tx("3", TransactionType.EXPENSE, 1_000, account = "bank"),
            tx("4", TransactionType.TRANSFER, 2_000, from = "bank", to = "cash"),
        )
        assertEquals(14_000, BalanceCalculator.totalDeposits(bank, txs))
        assertEquals(3_000, BalanceCalculator.totalWithdrawals(bank, txs))
    }

    @Test fun periodFilterIsHalfOpen() {
        val txs = listOf(tx("1", TransactionType.INCOME, 100, date = 10, account = "bank"), tx("2", TransactionType.INCOME, 200, date = 20, account = "bank"))
        assertEquals(100, BalanceCalculator.income(txs, 10, 20))
    }
}
