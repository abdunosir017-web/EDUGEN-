package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val username: String,
    val password: String,
    val role: String, // student, teacher, parent, admin
    val name: String,
    val cls: String? = null, // e.g. "9-A"
    val subject: String? = null, // for teachers
    var coins: Int = 0, // current balance
    val childId: String? = null, // for parents
    val av: String,
    val colorHex: String
)

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey val id: String,
    val date: String,
    val fromId: String,
    val fromName: String,
    val toId: String,
    val toName: String,
    val amt: Int,
    val type: String, // deposit, withdraw, transfer
    val cat: String, // e.g. "Akademik", "Faollik"
    val note: String,
    val timestamp: Long
)

@Entity(tableName = "auctions")
data class AuctionEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val desc: String,
    val startPrice: Int,
    var currentBid: Int,
    var highestBidderId: String?,
    var highestBidderName: String?,
    var timerSeconds: Int
)

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val emoji: String,
    val category: String,
    val price: Int,
    val content: String,
    val colorHex: String
)

@Entity(tableName = "book_ownerships", primaryKeys = ["userId", "bookId"])
data class BookOwnershipEntity(
    val userId: String,
    val bookId: String
)

@Entity(tableName = "audit_logs")
data class AuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String, // ok, warn, violation
    val msg: String,
    val time: String
)
