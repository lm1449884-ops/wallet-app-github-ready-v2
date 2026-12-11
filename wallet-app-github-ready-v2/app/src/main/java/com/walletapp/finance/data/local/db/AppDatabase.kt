package com.walletapp.finance.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.walletapp.finance.data.local.entity.*

// DAOs are added in Phase 3.
@Database(
    entities = [AccountEntity::class, CategoryEntity::class, TransactionEntity::class, SavingsGoalEntity::class, BudgetEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase()
