package com.smartfinance.planner.presentation.prep

/** Route string for a person's talking-points screen. Registered in MainActivity.kt. */
fun personRoute(personId: Long): String = "person_points/$personId"

/** Builds the exact route string registered in MainActivity.kt for person points. */
fun personPointsRoute(personId: Long): String = "person_points/$personId"