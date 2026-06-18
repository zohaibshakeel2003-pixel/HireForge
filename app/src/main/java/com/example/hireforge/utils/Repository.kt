package com.example.hireforge.utils

import android.system.Os.close
import com.example.hireforge.tables.ApplicationEntity
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.tables.UserProfile
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlin.jvm.java

class HireForgeRepository(private val dao: HireForgeDao) {

    // Profile & User
    suspend fun saveInitialProfile(profile: UserProfile) = dao.insertUserProfile(profile)

    suspend fun updateFullProfile(user: UserEntity) = dao.insertUserEntity(user)

    // HireForgeRepository.kt mein
    suspend fun getUserDetails(userId: String): UserProfile? {
        return dao.getUserEntityById(userId)
    }

    // Jobs
    val allJobs: Flow<List<JobEntity>> = dao.getAllJobs()

    suspend fun postJob(job: JobEntity) = dao.insertJob(job)

    fun getMyJobs(employerId: String) = dao.getJobsByEmployer(employerId)

    // Applications
    suspend fun applyToJob(app: ApplicationEntity) = dao.applyForJob(app)

    fun searchJobs(title: String?, city: String?, salary: Double?) =
        dao.getFilteredJobs(
            title = if (title.isNullOrEmpty()) null else title,
            city = if (city.isNullOrEmpty()) null else city,
            minSalary = salary
        )

    suspend fun deleteJob(job: JobEntity) {
        dao.deleteJob(job)
    }

    suspend fun updateJob(job: JobEntity) {
        dao.updateJob(job)
    }

    fun checkIfApplied(jobId: String, userId: String): Flow<Boolean> =
        dao.checkIfApplied(jobId, userId)

    // HireForgeRepository.kt

    // 1. Data fetch karne ke liye (Flow)
    fun getUserById(id: String): Flow<UserEntity?> {
        return dao.getUserById(id)
    }

    // 2. Data update karne ke liye (Suspend)
    suspend fun updateUser(user: UserEntity) {
        dao.updateUser(user)
    }

    fun getJobsAppliedByUser(seekerId: String): Flow<List<JobEntity>> {
        return dao.getJobsAppliedByUser(seekerId)
    }

    fun getApplicantsForJob(jobId: String): Flow<List<UserEntity>> {
        return dao.getApplicantsForJob(jobId)
    }

    // HireForgeRepository.kt mein top par:
    private val firebaseDb = FirebaseDatabase.getInstance().getReference("user_chats")

    fun getUserChatList(userId: String): Flow<List<ChatSummary>> = callbackFlow {
        val userChatRef = firebaseDb.child(userId)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val chats = snapshot.children.mapNotNull { it.getValue(ChatSummary::class.java) }
                    .sortedByDescending { it.timestamp }
                trySend(chats)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        userChatRef.addValueEventListener(listener)

        // Jab Flow close ho to listener remove kar dein taake memory leak na ho
        awaitClose { userChatRef.removeEventListener(listener) }
    }

    // HireForgeRepository.kt

    fun getApplicantCountForJob(jobId: String): Flow<Int> = callbackFlow {
        val db = FirebaseDatabase.getInstance().getReference("applications")

        // Sirf us jobId wali applications ka query banayein
        val query = db.orderByChild("jobId").equalTo(jobId)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                // Jitni children milengi, utne applicants hain
                val count = snapshot.childrenCount.toInt()
                trySend(count)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }
}