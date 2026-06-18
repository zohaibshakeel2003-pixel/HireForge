package com.example.hireforge.utils

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hireforge.tables.ApplicationEntity
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.tables.UserProfile
import com.google.android.play.integrity.internal.u
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.firestore.auth.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(private val repository: HireForgeRepository) : ViewModel() {
    // Filter states
    // 1. In states ko as it is rehne dein
    var searchQuery = mutableStateOf("")
    var selectedCity = mutableStateOf<String?>(null)
    var minSalary = mutableStateOf<Double?>(null)

    // 2. filteredJobs ko is tarah initialize karein
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val filteredJobs: Flow<List<JobEntity>> = snapshotFlow {
        // Yeh block track karega jab bhi in mein se koi aik change hoga
        Triple(searchQuery.value, selectedCity.value, minSalary.value)
    }.flatMapLatest { (query, city, salary) ->
        // Yeh seedha aapki Repository ka function call karega
        repository.searchJobs(query, city, salary)
    }
//
//    // Jobs list jo UI observe karegi
//    private val _filteredJobs = MutableStateFlow<List<JobEntity>>(emptyList())
//    val filteredJobs = _filteredJobs.asStateFlow()

    // Function jo UI call karegi filter badalne par
//    fun applyFilters() {
//        viewModelScope.launch {
//            repository.searchJobs(
//                title = searchQuery.value,
//                city = selectedCity.value,
//                salary = minSalary.value
//            ).collect { list ->
//                _filteredJobs.value = list
//            }
//        }
//    }

    // Jobs List for Seeker Home
    val availableJobs = repository.allJobs.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList()
    )

    // 1. Signup ke waqt call hoga
    fun saveInitialSignupData(id: String, email: String, role: String,name: String) {
        viewModelScope.launch(Dispatchers.IO) { // IO thread zaroori hai
            try {
                val profile = UserProfile(id, role, email, name)
                repository.saveInitialProfile(profile)
                Log.d("ROOM_DB", "Data Saved Successfully for $id")
            } catch (e: Exception) {
                Log.e("ROOM_DB", "Error saving to Room: ${e.message}")
            }
        }
    }

    // 2. Profile Setup ke waqt call hoga
    fun completeUserProfile(user: UserEntity) {
        viewModelScope.launch {
            repository.updateFullProfile(user)
        }
    }

    // 3. Job Post karne ke liye
    fun postNewJob(title: String, desc: String, salary: Double, city: String, category: String,name: String) {
        val currentUserId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: ""
        val dbRef = com.google.firebase.database.FirebaseDatabase.getInstance().getReference("jobs")
        val uniqueJobId = dbRef.push().key ?: System.currentTimeMillis().toString()
        viewModelScope.launch {
            repository.postJob(JobEntity(uniqueJobId, currentUserId, name, title, desc, salary, city,category))
        }
    }

    // MainViewModel.kt ke andar
    fun getEmployerJobs(userId: String): Flow<List<JobEntity>> {
        return repository.getMyJobs(userId)
    }

    // Delete function bhi agar missing hai to:
    fun deleteJob(job: JobEntity) {
        viewModelScope.launch {
            repository.deleteJob(job)
        }
    }

    // Update function:
    fun updateJob(job: JobEntity) {
        viewModelScope.launch {
            repository.updateJob(job)
        }
    }

    // MainViewModel.kt mein add karein
    fun getUserRole(uid: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val profile = repository.getUserDetails(uid) // Ye function humne pehle banaya tha
            onResult(profile?.role ?: "Seeker") // Default "Seeker" agar kuch na mile
        }
    }
    var isLoading = mutableStateOf(false)
        private set

    fun setLoading(loading: Boolean) {
        isLoading.value = loading
    }

    fun applyForJob(jobId: String, userId: String, userName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val newApplication = ApplicationEntity(
                    appliedJobId = jobId,
                    seekerId = userId,
                    seekerName = userName
                    // appliedDate khud ba khud current time le legi
                )
                repository.applyToJob(newApplication)
                Log.d("DB_SUCCESS", "Application saved for job: $jobId")
            } catch (e: Exception) {
                Log.e("DB_ERROR", "Apply failed: ${e.message}")
            }
        }
    }

    fun getJobById(jobId: String): JobEntity? {
        // Ye aapki local list (availableJobs) mein se dhoond lega
        return availableJobs.value.find { it.jobId == jobId }
    }
    fun checkIfApplied(jobId: String, userId: String): Flow<Boolean> {
        return repository.checkIfApplied(jobId, userId)
    }

    // MainViewModel.kt

    // User ka data observe karne ke liye
    fun getUserById(id: String): Flow<UserEntity?> {
        return repository.getUserById(id)
    }

    // User data update karne ke liye
    fun updateUser(user: UserEntity) {
        // viewModelScope use karne se ye background thread par chalega
        // aur jab ViewModel destroy hoga to operation bhi safe rahay ga
        viewModelScope.launch(Dispatchers.IO) {
            try {
                repository.updateUser(user)
                // Agar aap chahain to yahan Success state handle kar sakte hain
            } catch (e: Exception) {
                // Error handling agar database mein koi masla aaye
                e.printStackTrace()
            }
        }
    }

    fun getJobsAppliedByUser(seekerId: String): Flow<List<JobEntity>> {
        return repository.getJobsAppliedByUser(seekerId)
    }

    fun getApplicantsForJob(jobId: String): Flow<List<UserEntity>> {
        return repository.getApplicantsForJob(jobId)
    }

    fun sendMessage(
        chatId: String,
        message: Message,
        senderName: String,
        receiverName: String
    ) {
        val db = FirebaseDatabase.getInstance()

        // 1. Asal Message save karein (Jo ChatDetailScreen mein dikhta hai)
        db.getReference("chats").child(chatId).push().setValue(message)

        // 2. Sender (Seeker) ki Chat List update karein
        val senderSummary = ChatSummary(
            chatId = chatId,
            otherUserId = message.receiverId,
            otherUserName = receiverName,
            lastMessage = message.message,
            timestamp = message.timestamp
        )
        db.getReference("user_chats").child(message.senderId).child(message.receiverId).setValue(senderSummary)

        // 3. Receiver (Employer) ki Chat List update karein
        val receiverSummary = ChatSummary(
            chatId = chatId,
            otherUserId = message.senderId,
            otherUserName = senderName,
            lastMessage = message.message,
            timestamp = message.timestamp
        )
        db.getReference("user_chats").child(message.receiverId).child(message.senderId).setValue(receiverSummary)
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("chats").child(chatId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val messages = snapshot.children.mapNotNull { it.getValue(Message::class.java) }
                trySend(messages)
            }
            override fun onCancelled(error: DatabaseError) { close(error.toException()) }
        }
        db.addValueEventListener(listener)
        awaitClose { db.removeEventListener(listener) }
    }

    fun getUserChatList(userId: String) = repository.getUserChatList(userId)

    // MainViewModel.kt

    fun getApplicantCount(jobId: String) = repository.getApplicantCountForJob(jobId)

    // MainViewModel.kt
    var unreadCount by mutableStateOf(0)

    fun observeUnreadMessages(currentUserId: String) {
        val db = FirebaseDatabase.getInstance().getReference("user_chats").child(currentUserId)

        db.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Aap apni logic ke mutabiq count calculate kar sakte hain
                // Simple tareeqa: Agar user ne chat nahi kholi to count barha dein
                // Abhi ke liye hum sirf list ki size ya koi flag check kar sakte hain
                unreadCount = snapshot.children.count { it.child("read").value == false }
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // MainViewModel.kt ke andar
    var hasShownWelcomePopup = mutableStateOf(false)

}