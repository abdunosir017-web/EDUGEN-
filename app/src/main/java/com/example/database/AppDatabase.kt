package com.example.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        TransactionEntity::class,
        AuctionEntity::class,
        BookEntity::class,
        BookOwnershipEntity::class,
        AuditLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun transactionDao(): TransactionDao
    abstract fun auctionDao(): AuctionDao
    abstract fun bookDao(): BookDao
    abstract fun bookOwnershipDao(): BookOwnershipDao
    abstract fun auditLogDao(): AuditLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "edcoin_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database)
                }
            }
        }

        suspend fun populateDatabase(db: AppDatabase) {
            // 1. Prepopulate Users
            val users = listOf(
                UserEntity("u1", "azizbek", "student1", "student", "Azizbek Aliyev", "9-A", null, 540, null, "AA", "#1565C0"),
                UserEntity("u2", "malika", "student2", "student", "Malika Yusupova", "9-A", null, 310, null, "MY", "#7B1FA2"),
                UserEntity("u3", "jasur", "student3", "student", "Jasur Toshmatov", "9-A", null, 720, null, "JT", "#2E7D32"),
                UserEntity("u4", "zulfiya", "student4", "student", "Zulfiya Rahimova", "9-A", null, 195, null, "ZR", "#E65100"),
                UserEntity("u5", "bobur", "student5", "student", "Bobur Hasanov", "9-A", null, 490, null, "BH", "#00695C"),
                
                UserEntity("t1", "karimov", "pass1", "teacher", "O. Karimov", null, "Adabiyot", 0, null, "OK", "#0F2A6E"),
                UserEntity("t2", "yusupova", "pass2", "teacher", "M. Yusupova", null, "Biologiya", 0, null, "MU", "#880E4F"),
                
                UserEntity("p1", "aliyev_ota", "parent1", "parent", "A. Aliyev (Ota)", null, null, 0, "u1", "PA", "#1565C0"),
                UserEntity("p2", "yusupov_ona", "parent2", "parent", "M. Yusupova (Ona)", null, null, 0, "u2", "PY", "#7B1FA2"),
                UserEntity("p3", "toshmatov_ota", "parent3", "parent", "T. Toshmatov (Ota)", null, null, 0, "u3", "PT", "#2E7D32"),
                UserEntity("p4", "rahimov_ona", "parent4", "parent", "R. Rahimova (Ona)", null, null, 0, "u4", "PR", "#E65100"),
                UserEntity("p5", "hasanov_ota", "parent5", "parent", "H. Hasanov (Ota)", null, null, 0, "u5", "PH", "#00695C"),
                
                UserEntity("a1", "abdunosirabdulazizov", "12345678", "admin", "Abdunosir Abdulazizov", null, null, 0, null, "AA", "#1B5E20")
            )
            db.userDao().insertUsers(users)

            // 2. Prepopulate Transactions
            val txns = listOf(
                TransactionEntity("x1", "2026-07-12", "t1", "O. Karimov", "u1", "Azizbek Aliyev", 20, "deposit", "Akademik", "O'tkan kunlar tahlili", 1715385600000L),
                TransactionEntity("x2", "2026-07-11", "t2", "M. Yusupova", "u1", "Azizbek Aliyev", 10, "deposit", "Faollik", "Sinf faolligi", 1715299200000L),
                TransactionEntity("x3", "2026-07-10", "u1", "Azizbek Aliyev", "store", "Do'kon", 15, "withdraw", "Do'kon", "Daftar xaridi", 1715212800000L),
                TransactionEntity("x4", "2026-07-12", "t1", "O. Karimov", "u3", "Jasur Toshmatov", 50, "deposit", "Akademik", "Olimpiada g'olibi", 1715385600000L),
                TransactionEntity("x5", "2026-07-11", "t2", "M. Yusupova", "u2", "Malika Yusupova", 20, "deposit", "Biologiya", "Nazorat ishi: a'lo", 1715299200000L),
                TransactionEntity("x6", "2026-07-09", "u2", "Malika Yusupova", "u5", "Bobur Hasanov", 10, "transfer", "O'tkazma", "Kitob uchun", 1715126400000L),
                TransactionEntity("x7", "2026-07-08", "t1", "O. Karimov", "u5", "Bobur Hasanov", 30, "deposit", "Ijodkorlik", "Ijodiy ish uchun", 1715040000000L),
                TransactionEntity("x8", "2026-07-07", "t2", "M. Yusupova", "u4", "Zulfiya Rahimova", 15, "deposit", "Faollik", "Darsda faollik", 1714953600000L)
            )
            db.transactionDao().insertTransactions(txns)

            // 3. Prepopulate Auctions
            val auctions = listOf(
                AuctionEntity("a1", "Yangi Daftar", "📓", "96 bet, chiziqli", 30, 35, "u3", "Jasur Toshmatov", 3580),
                AuctionEntity("a2", "Qalam to'plami", "✏️", "12 ta rangli qalam", 25, 25, null, null, 7180),
                AuctionEntity("a3", "Dars imtiyozi", "🎟️", "1 ta maxsus talon", 100, 120, "u1", "Azizbek Aliyev", 1780),
                AuctionEntity("a4", "Kitob", "📚", "Badiiy adabiyot", 50, 50, null, null, 5380)
            )
            db.auctionDao().insertAuctions(auctions)

            // 4. Prepopulate Books
            val books = listOf(
                BookEntity("b1", "Dunyoning ishlari", "O'tkir Hoshimov", "📖", "Badiiy adabiyot", 0, DefaultBooks.b1Content, "#1565C0"),
                BookEntity("b2", "Mol xona", "Jorj Oruell (tarj: K.Baxriyev)", "🐷", "Jahon klassikasi", 0, DefaultBooks.b2Content, "#2E7D32"),
                BookEntity("b4", "Alkimyogar", "Paulo Koelyo", "⚗️", "Jahon adabiyoti", 0, DefaultBooks.b4Content, "#F57C00"),
                BookEntity("b5", "Odam bo'lish qiyin", "O'lmas Umarbekov", "🤔", "O'zbek klassikasi", 0, DefaultBooks.b5Content, "#6A1B9A"),
                BookEntity("b6", "Anor", "Abdulla Qahhor", "🍎", "O'zbek klassikasi", 0, DefaultBooks.b6Content, "#C62828"),
                BookEntity("b7", "Oydin tunlar", "F.M. Dostoyevskiy (tarj: Nurbek)", "🌙", "Rus klassikasi", 0, DefaultBooks.b7Content, "#00695C")
            )
            db.bookDao().insertBooks(books)

            // 5. Prepopulate Audit Logs
            val logs = listOf(
                AuditLogEntity(type = "ok", msg = "Tizim ishga tushirildi", time = "2026-07-12 08:00"),
                AuditLogEntity(type = "warn", msg = "Foydalanuvchi 'azizbek' 3 marta noto'g'ri parol", time = "2026-07-12 09:14"),
                AuditLogEntity(type = "violation", msg = "O'quvchi o'qituvchi nomi bilan kirmoqchi bo'ldi", time = "2026-07-12 10:22"),
                AuditLogEntity(type = "ok", msg = "Admin: +50 EC \u2192 Jasur Toshmatov (Olimpiada mukofoti)", time = "2026-07-12 11:00")
            )
            db.auditLogDao().insertLogs(logs)
        }
    }
}
