# Architecture
UI (Compose) -> ViewModel (StateFlow) -> UseCases -> Repositories -> Room (source of truth) <-> Firestore (backup/sync mirror).
Balances are derived. IDs are UUIDs (upsert on restore = no duplicates). Soft delete via deletedAt. Conflict rule: last-write-wins by updatedAt.
Transfers are not income/expense. Savings are allocations, not income.
