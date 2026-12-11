package com.walletapp.finance.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.walletapp.finance.domain.model.AccountType
import com.walletapp.finance.domain.model.CategoryType
import com.walletapp.finance.domain.model.TransactionType

// IDs are device-generated UUIDs so restore/sync can upsert by id and never duplicate.
// Balances are NOT stored; they are derived from openingBalance + transactions.

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey val id: String,
    val type: AccountType,
    val name: String,
    val bankName: String? = null,
    val accountNumberEnc: String? = null, // AES-GCM ciphertext (Keystore), added in Phase 8
    val openingBalance: Long = 0,
    val colorHex: String? = null,
    val isArchived: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: CategoryType,
    val parentId: String? = null,
    val iconKey: String = "category",
    val colorHex: String? = null,
    val isDefault: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(
    tableName = "transactions",
    indices = [Index("date"), Index("accountId"), Index("categoryId"), Index("goalId"), Index("deletedAt")],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val type: TransactionType,
    val amount: Long, // always > 0
    val date: Long,   // epoch millis
    val accountId: String? = null,     // INCOME / EXPENSE
    val fromAccountId: String? = null, // TRANSFER
    val toAccountId: String? = null,   // TRANSFER
    val categoryId: String? = null,
    val goalId: String? = null,        // SAVINGS_*
    val description: String = "",
    val attachmentPath: String? = null,
    val attachmentCloudUrl: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "savings_goals")
data class SavingsGoalEntity(
    @PrimaryKey val id: String,
    val name: String,
    val targetAmount: Long,
    val targetDate: Long? = null,
    val isEmergencyFund: Boolean = false,
    val iconKey: String = "savings",
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)

@Entity(tableName = "budgets", indices = [Index("month")])
data class BudgetEntity(
    @PrimaryKey val id: String,
    val month: String,            // "YYYY-MM"
    val categoryId: String? = null, // null = overall monthly budget
    val limitAmount: Long,
    val warnAtPercent: Int = 80,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long? = null,
)
