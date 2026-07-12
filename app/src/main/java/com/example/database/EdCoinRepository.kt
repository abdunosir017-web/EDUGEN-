package com.example.database

import kotlinx.coroutines.flow.Flow

class EdCoinRepository(private val db: AppDatabase) {
    val allUsers: Flow<List<UserEntity>> = db.userDao().getAllUsers()

    suspend fun getUserById(id: String): UserEntity? = db.userDao().getUserById(id)

    suspend fun getUserByUsername(username: String): UserEntity? = db.userDao().getUserByUsername(username)

    suspend fun insertUser(user: UserEntity) = db.userDao().insertUser(user)

    suspend fun updateUser(user: UserEntity) = db.userDao().updateUser(user)

    val allTransactions: Flow<List<TransactionEntity>> = db.transactionDao().getAllTransactions()

    fun getTransactionsForUser(userId: String): Flow<List<TransactionEntity>> =
        db.transactionDao().getTransactionsForUser(userId)

    suspend fun insertTransaction(transaction: TransactionEntity) =
        db.transactionDao().insertTransaction(transaction)

    val allAuctions: Flow<List<AuctionEntity>> = db.auctionDao().getAllAuctions()

    suspend fun getAuctionById(id: String): AuctionEntity? = db.auctionDao().getAuctionById(id)

    suspend fun insertAuction(auction: AuctionEntity) = db.auctionDao().insertAuction(auction)

    suspend fun deleteAuction(auction: AuctionEntity) = db.auctionDao().deleteAuction(auction)

    val allBooks: Flow<List<BookEntity>> = db.bookDao().getAllBooks()

    fun getOwnedBooksForUser(userId: String): Flow<List<BookOwnershipEntity>> =
        db.bookOwnershipDao().getOwnedBooksForUser(userId)

    suspend fun insertOwnership(ownership: BookOwnershipEntity) =
        db.bookOwnershipDao().insertOwnership(ownership)

    val allLogs: Flow<List<AuditLogEntity>> = db.auditLogDao().getAllLogs()

    suspend fun insertLog(log: AuditLogEntity) = db.auditLogDao().insertLog(log)
}
