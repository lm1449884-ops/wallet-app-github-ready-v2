# Database Schema
Tables: accounts, categories, transactions, savings_goals, budgets (see data/local/entity/Entities.kt).
Firestore mirror: users/{uid}/{accounts|categories|transactions|goals|budgets}/{id}.
Indexes on transactions: date, accountId, categoryId, goalId, deletedAt.
