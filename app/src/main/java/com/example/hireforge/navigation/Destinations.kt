package com.example.hireforge.navigation

interface Destinations {
    val route: String
}

object Login: Destinations{
    override val route: String = "login"
}

object Signup: Destinations{
    override val route: String = "signup"
}

object JobSeekerHome: Destinations{
    override val route: String = "jobSeekerHome"
}

object EmployerHome: Destinations{
    override val route: String = "employerHome"
}


