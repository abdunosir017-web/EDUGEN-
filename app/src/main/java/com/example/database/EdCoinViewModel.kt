package com.example.database

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

class EdCoinViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = EdCoinRepository(db)

    // UI States
    private val _currentUser = MutableStateFlow<UserEntity?>(null)
    val currentUser: StateFlow<UserEntity?> = _currentUser.asStateFlow()

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    private val _toastMessage = MutableStateFlow<Pair<String, String>?>(null) // Message to Type (success, error, warning, info)
    val toastMessage: StateFlow<Pair<String, String>?> = _toastMessage.asStateFlow()

    // Database Reactive Flows
    val users: StateFlow<List<UserEntity>> = repository.allUsers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionEntity>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auctions: StateFlow<List<AuctionEntity>> = repository.allAuctions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val books: StateFlow<List<BookEntity>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val logs: StateFlow<List<AuditLogEntity>> = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active screen / panel switching
    private val _currentPanel = MutableStateFlow("home")
    val currentPanel: StateFlow<String> = _currentPanel.asStateFlow()

    init {
        // Start live auction countdown timer
        viewModelScope.launch {
            while (true) {
                delay(1000)
                updateAuctionTimers()
            }
        }
    }

    fun switchPanel(panel: String) {
        _currentPanel.value = panel
    }

    fun showToast(msg: String, type: String = "info") {
        _toastMessage.value = Pair(msg, type)
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    // Authentication
    fun login(usernameInput: String, passwordInput: String, role: String) {
        viewModelScope.launch {
            val username = usernameInput.trim()
            val password = passwordInput

            // Rule: student cannot use teacher username
            if (role == "student") {
                val teachers = users.value.filter { it.role == "teacher" }
                val isTeacherUsername = teachers.any { it.username.equals(username, ignoreCase = true) }
                if (isTeacherUsername) {
                    val logMsg = "O'quvchi o'qituvchi nomi bilan kirmoqchi bo'ldi: \"$username\""
                    repository.insertLog(AuditLogEntity(type = "violation", msg = logMsg, time = getCurrentDateTime()))
                    _loginError.value = "🚫 O'quvchilar o'qituvchi nomidan foydalana olmaydi!"
                    return@launch
                }
            }

            val matchedUser = users.value.find { 
                it.username.equals(username, ignoreCase = true) && 
                it.password == password && 
                it.role == role 
            }

            if (matchedUser != null) {
                _currentUser.value = matchedUser
                _loginError.value = null
                _currentPanel.value = "home"
                showToast("Xush kelibsiz, ${matchedUser.name}!", "success")
            } else {
                _loginError.value = "❌ Login yoki parol noto'g'ri. Rolni to'g'ri tanlang."
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _loginError.value = null
        _currentPanel.value = "home"
    }

    // Refresh current user from database
    fun refreshCurrentUser() {
        val current = _currentUser.value ?: return
        viewModelScope.launch {
            val fresh = repository.getUserById(current.id)
            if (fresh != null) {
                _currentUser.value = fresh
            }
        }
    }

    // Get transactions for currently logged in student/user
    fun getMyTransactions(): Flow<List<TransactionEntity>> {
        val uid = _currentUser.value?.id ?: ""
        return repository.getTransactionsForUser(uid)
    }

    // Get owned books for current user
    fun getMyOwnedBooks(): Flow<List<BookOwnershipEntity>> {
        val uid = _currentUser.value?.id ?: ""
        return repository.getOwnedBooksForUser(uid)
    }

    // 1. Student: Real-time money transfer
    fun doTransfer(toUserId: String, amount: Int, note: String) {
        viewModelScope.launch {
            val student = _currentUser.value ?: return@launch
            if (amount <= 0) {
                showToast("Miqdor 0 dan katta bo'lishi lozim", "error")
                return@launch
            }
            if (student.coins < amount) {
                showToast("Balans yetarli emas!", "error")
                return@launch
            }

            val targetStudent = repository.getUserById(toUserId)
            if (targetStudent == null) {
                showToast("O'quvchi topilmadi", "error")
                return@launch
            }

            // Perform transaction securely
            student.coins -= amount
            targetStudent.coins += amount

            repository.updateUser(student)
            repository.updateUser(targetStudent)

            val txn = TransactionEntity(
                id = generateUniqueId("x"),
                date = getCurrentDate(),
                fromId = student.id,
                fromName = student.name,
                toId = targetStudent.id,
                toName = targetStudent.name,
                amt = amount,
                type = "transfer",
                cat = "O'tkazma",
                note = note.ifEmpty { "O'tkazma" },
                timestamp = System.currentTimeMillis()
            )
            repository.insertTransaction(txn)

            _currentUser.value = student // Update state
            showToast("⚡ $amount EC ${targetStudent.name}ga yuborildi", "success")
        }
    }

    // 2. Student: Spend/Withdraw coins (e.g. store purchase)
    fun doWithdraw(amount: Int, reason: String) {
        viewModelScope.launch {
            val student = _currentUser.value ?: return@launch
            val trimmedReason = reason.trim()
            if (trimmedReason.isEmpty()) {
                showToast("Sabab kiritish majburiy!", "error")
                return@launch
            }
            if (amount <= 0) {
                showToast("Miqdor 0 dan katta bo'lishi lozim", "error")
                return@launch
            }
            if (student.coins < amount) {
                showToast("Balans yetarli emas!", "error")
                return@launch
            }

            student.coins -= amount
            repository.updateUser(student)

            val txn = TransactionEntity(
                id = generateUniqueId("x"),
                date = getCurrentDate(),
                fromId = student.id,
                fromName = student.name,
                toId = "store",
                toName = "Do'kon",
                amt = amount,
                type = "withdraw",
                cat = "Do'kon",
                note = trimmedReason,
                timestamp = System.currentTimeMillis()
            )
            repository.insertTransaction(txn)

            _currentUser.value = student
            showToast("📤 $amount EC sarflandi", "warning")
        }
    }

    // 3. Teacher: Award coins to student
    fun teacherGiveCoins(studentId: String, amount: Int, category: String, reason: String) {
        viewModelScope.launch {
            val teacher = _currentUser.value ?: return@launch
            val trimmedReason = reason.trim()
            if (trimmedReason.isEmpty()) {
                showToast("Izoh kiritish majburiy!", "error")
                return@launch
            }

            val targetStudent = repository.getUserById(studentId)
            if (targetStudent == null) {
                showToast("O'quvchi topilmadi", "error")
                return@launch
            }

            targetStudent.coins += amount
            repository.updateUser(targetStudent)

            val txn = TransactionEntity(
                id = generateUniqueId("x"),
                date = getCurrentDate(),
                fromId = teacher.id,
                fromName = teacher.name,
                toId = targetStudent.id,
                toName = targetStudent.name,
                amt = amount,
                type = "deposit",
                cat = category,
                note = trimmedReason,
                timestamp = System.currentTimeMillis()
            )
            repository.insertTransaction(txn)

            val auditMsg = "${teacher.name} \u2192 ${targetStudent.name}: +$amount EC ($category: $trimmedReason)"
            repository.insertLog(AuditLogEntity(type = "ok", msg = auditMsg, time = getCurrentDateTime()))

            showToast("✅ ${targetStudent.name}ga +$amount EC berildi", "success")
        }
    }

    // 4. Admin: Mint/Adjust coins
    fun adminAdjustCoins(studentId: String, action: String, amount: Int, reason: String) {
        viewModelScope.launch {
            val admin = _currentUser.value ?: return@launch
            val trimmedReason = reason.trim()
            if (trimmedReason.isEmpty()) {
                showToast("Izoh kiritish majburiy!", "error")
                return@launch
            }
            if (amount <= 0) {
                showToast("Miqdor kiritilishi kerak", "error")
                return@launch
            }

            val targetStudent = repository.getUserById(studentId)
            if (targetStudent == null) {
                showToast("O'quvchi topilmadi", "error")
                return@launch
            }

            if (action == "add") {
                targetStudent.coins += amount
                val txn = TransactionEntity(
                    id = generateUniqueId("x"),
                    date = getCurrentDate(),
                    fromId = "admin",
                    fromName = "Admin",
                    toId = targetStudent.id,
                    toName = targetStudent.name,
                    amt = amount,
                    type = "deposit",
                    cat = "Admin",
                    note = trimmedReason,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertTransaction(txn)

                val auditMsg = "Admin: +$amount EC \u2192 ${targetStudent.name} ($trimmedReason)"
                repository.insertLog(AuditLogEntity(type = "ok", msg = auditMsg, time = getCurrentDateTime()))
                showToast("✅ ${targetStudent.name}: +$amount EC", "success")

            } else {
                if (targetStudent.coins < amount) {
                    showToast("O'quvchi balansi yetarli emas!", "error")
                    return@launch
                }
                targetStudent.coins -= amount
                val txn = TransactionEntity(
                    id = generateUniqueId("x"),
                    date = getCurrentDate(),
                    fromId = targetStudent.id,
                    fromName = targetStudent.name,
                    toId = "admin",
                    toName = "Admin",
                    amt = amount,
                    type = "withdraw",
                    cat = "Admin",
                    note = trimmedReason,
                    timestamp = System.currentTimeMillis()
                )
                repository.insertTransaction(txn)

                val auditMsg = "Admin: -$amount EC \u2190 ${targetStudent.name} ($trimmedReason)"
                repository.insertLog(AuditLogEntity(type = "ok", msg = auditMsg, time = getCurrentDateTime()))
                showToast("✅ ${targetStudent.name}: -$amount EC", "success")
            }

            repository.updateUser(targetStudent)
        }
    }

    // 5. Auction: Bid on an active lot
    fun bidInAuction(auctionId: String, bidAmount: Int) {
        viewModelScope.launch {
            val student = _currentUser.value ?: return@launch
            if (student.role != "student") {
                showToast("Faqat o'quvchilar taklif berishi mumkin", "error")
                return@launch
            }

            val auction = repository.getAuctionById(auctionId)
            if (auction == null) {
                showToast("Lot topilmadi", "error")
                return@launch
            }

            if (auction.timerSeconds <= 0) {
                showToast("Vaqt tugagan!", "error")
                return@launch
            }

            if (bidAmount <= auction.currentBid) {
                showToast("Taklif joriy taklifdan yuqori bo'lishi kerak!", "error")
                return@launch
            }

            if (student.coins < bidAmount) {
                showToast("Balans yetarli emas!", "error")
                return@launch
            }

            // Place bid
            auction.currentBid = bidAmount
            auction.highestBidderId = student.id
            auction.highestBidderName = student.name
            repository.insertAuction(auction)

            showToast("✅ Taklifingiz qabul qilindi: $bidAmount EC", "success")
        }
    }

    // 6. Admin: Add new auction lot
    fun addAuctionLot(name: String, emoji: String, desc: String, startPrice: Int) {
        viewModelScope.launch {
            val trimmedName = name.trim()
            val trimmedDesc = desc.trim()
            if (trimmedName.isEmpty() || startPrice <= 0) {
                showToast("Nomi va narxni kiriting", "error")
                return@launch
            }

            val lot = AuctionEntity(
                id = generateUniqueId("a"),
                name = trimmedName,
                emoji = emoji.ifEmpty { "🎁" },
                desc = trimmedDesc.ifEmpty { trimmedName },
                startPrice = startPrice,
                currentBid = startPrice,
                highestBidderId = null,
                highestBidderName = null,
                timerSeconds = 3600 // 1 hour
            )
            repository.insertAuction(lot)
            showToast("✅ Lot qo'shildi", "success")
        }
    }

    // 7. Admin: Delete auction lot
    fun deleteAuctionLot(lot: AuctionEntity) {
        viewModelScope.launch {
            repository.deleteAuction(lot)
            showToast("🗑 Lot o'chirildi", "warning")
        }
    }

    // 8. Student: Buy free book (since price is 0, we can add it and read it)
    fun buyFreeBook(bookId: String) {
        viewModelScope.launch {
            val student = _currentUser.value ?: return@launch
            val ownership = BookOwnershipEntity(student.id, bookId)
            repository.insertOwnership(ownership)
            showToast("📚 Kitob kutubxonangizga qo'shildi", "success")
        }
    }

    // Helpers
    private suspend fun updateAuctionTimers() {
        withContext(Dispatchers.IO) {
            val activeAuctions = db.auctionDao().getAuctionById("a1") // Trigger pull or use simple updates
            val all = db.auctionDao().getAllAuctions().first()
            all.forEach { auction ->
                if (auction.timerSeconds > 0) {
                    auction.timerSeconds -= 1
                    db.auctionDao().insertAuction(auction)
                }
            }
        }
    }

    private fun generateUniqueId(prefix: String): String {
        return prefix + System.currentTimeMillis().toString().takeLast(6)
    }

    private fun getCurrentDate(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    }

    private fun getCurrentDateTime(): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
    }
}
