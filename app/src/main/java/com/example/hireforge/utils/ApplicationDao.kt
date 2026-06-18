package com.example.hireforge.utils

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.hireforge.tables.ApplicationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface pplicationDao {
    @Insert
    suspend fun applyForJob(application: ApplicationEntity)

    // Job Seeker apni applications dekh sakay
    @Query("SELECT * FROM applications WHERE seekerEmail = :email")
    fun getMyApplications(email: String): Flow<List<ApplicationEntity>>

    // Employer dekh sakay k uski specific job pe kitne log hain
    @Query("SELECT * FROM applications WHERE appliedJobId = :jobId")
    fun getApplicantsForJob(jobId: Int): Flow<List<ApplicationEntity>>
}
