//package com.example.hireforge.utils
//
//import android.app.Application
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//
//class MainViewModelFactory(private val repository: HireForgeRepository) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>): T {
//        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
//            return MainViewModel(repository) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}
//
//class HireForgeApplication : Application() {
//    // Database aur Repository ko lazy initialize karna taake memory tabhi use ho jab zaroorat ho
//    val database by lazy { HireForgeDatabase.getDatabase(this) }
//    val repository by lazy { HireForgeRepository(database.hireForgeDao()) }
//}