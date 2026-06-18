package com.example.hireforge.tables

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val userId: String,
    val email: String, // Email unique hai is liye PK banaya
    val name: String,
    val contact: String = "",
    val role: String, // Employer ya Job Seeker
    val city: String,
    val bio: String = "",
    val experience: String = "",
    val skills: String = "",
    val education: String = ""
)

// Signup data store
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey()
    val id: String,
    val role: String,
    val email: String,
    val name: String
)

// Jobs store
@Entity(tableName = "jobs")
data class JobEntity(
    @PrimaryKey val jobId: String,
    val employerID: String,
    val employerName: String, // Kis ne post ki
    val title: String,
    val description: String,
    val salary: Double,
    val city: String,
    val category: String, // Filter ke liye
    val postedDate: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "applications"
)
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val applicationId: Int = 0,
    val appliedJobId: String,
    val seekerId: String, // Firebase UID yahan store hogi
    val seekerName: String,
    val appliedDate: Long = System.currentTimeMillis()
)