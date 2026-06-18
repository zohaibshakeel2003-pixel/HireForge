package com.example.hireforge.utils

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.hireforge.tables.ApplicationEntity
import com.example.hireforge.tables.JobEntity
import com.example.hireforge.tables.UserEntity
import com.example.hireforge.tables.UserProfile
import kotlinx.coroutines.flow.Flow

@Dao
interface HireForgeDao {
    // --- User Profile (Initial Signup) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserProfile(profile: UserProfile)

    @Query("SELECT * FROM user_profile WHERE id = :id")
    suspend fun getUserProfileById(id: String): UserProfile?

    // --- User Entity (Full Profile Info) ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserEntity(user: UserEntity)

    @Query("SELECT * FROM user_profile WHERE id = :id")
    suspend fun getUserEntityById(id: String): UserProfile?

    // --- Jobs ---
    @Insert
    suspend fun insertJob(job: JobEntity)

    @Query("SELECT * FROM jobs ORDER BY postedDate DESC")
    fun getAllJobs(): Flow<List<JobEntity>>

    @Query("SELECT * FROM jobs WHERE employerID = :empId")
    fun getJobsByEmployer(empId: String): Flow<List<JobEntity>>

    // --- Applications ---
    @Insert
    suspend fun applyForJob(app: ApplicationEntity)

    @Query("""
    SELECT * FROM jobs 
    WHERE (:title IS NULL OR title LIKE '%' || :title || '%')
    AND (:city IS NULL OR city = :city)
    AND (:minSalary IS NULL OR salary >= :minSalary)
    ORDER BY postedDate DESC
""")
    fun getFilteredJobs(
        title: String?,
        city: String?,
        minSalary: Double?
    ): Flow<List<JobEntity>>

    @Delete
    suspend fun deleteJob(job: JobEntity)

    @Update
    suspend fun updateJob(job: JobEntity)

    @Query("SELECT EXISTS(SELECT * FROM applications WHERE appliedJobId = :jobId AND seekerId = :userId)")
    fun checkIfApplied(jobId: String, userId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun updateUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE userId = :id")
    fun getUserById(id: String): Flow<UserEntity?>

    @Query("""
    SELECT jobs.* FROM jobs 
    INNER JOIN applications ON jobs.jobId = applications.appliedJobId 
    WHERE applications.seekerId = :seekerId
""")
    fun getJobsAppliedByUser(seekerId: String): Flow<List<JobEntity>>

    @Query("""
    SELECT users.* FROM users 
    INNER JOIN applications ON users.userId = applications.seekerId 
    WHERE applications.appliedJobId = :jobId
""")
    fun getApplicantsForJob(jobId: String): Flow<List<UserEntity>>

}