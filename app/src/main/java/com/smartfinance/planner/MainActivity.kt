package com.smartfinance.planner

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.DialogNavigator
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smartfinance.planner.di.AppPrefs
import com.smartfinance.planner.presentation.common.navigation.AppRoute
import com.smartfinance.planner.presentation.khatabook.PartyLedgerScreen
import com.smartfinance.planner.presentation.khatabook.PartyListScreen
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.presentation.dashboard.DashboardScreen
import com.smartfinance.planner.presentation.dashboard.DashboardViewModel
import com.smartfinance.planner.presentation.expense.ExpenseScreen
import com.smartfinance.planner.presentation.onboarding.OnboardingScreen
import com.smartfinance.planner.presentation.onboarding.OnboardingViewModel
import com.smartfinance.planner.presentation.planner.PurchaseConfirmationScreen
import com.smartfinance.planner.presentation.planner.PlanResultsScreen
import com.smartfinance.planner.presentation.planner.PlannerInputsScreen
import com.smartfinance.planner.presentation.planner.PlannerViewModel
import com.smartfinance.planner.presentation.prep.PeopleListScreen
import com.smartfinance.planner.presentation.prep.PersonTalkingPointsScreen
import com.smartfinance.planner.presentation.requirements.AddEditRequirementScreen
import com.smartfinance.planner.presentation.requirements.RequirementListScreen
import com.smartfinance.planner.presentation.requirements.RequirementViewModel
import com.smartfinance.planner.presentation.history.HistoryScreen
import com.smartfinance.planner.presentation.history.HistoryViewModel
import com.smartfinance.planner.presentation.settings.SettingsScreen
import com.smartfinance.planner.presentation.settings.SettingsViewModel
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val prefsName = AppPrefs.PREFS_NAME
    private val firstLaunchKey = AppPrefs.KEY_FIRST_LAUNCH

    // Set in onDestroy when this activity is destroyed due to a configuration change
    // (rotation). A process death (e.g. `am kill` / LMK) kills the process, so this
    // static resets to false and the recreated activity starts fresh instead of
    // restoring a possibly-invalid back stack (which Navigation-Compose crashes on).
    companion object {
        @Volatile
        private var wasConfigChange = false
    }

    override fun onDestroy() {
        wasConfigChange = isChangingConfigurations
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val prefs = remember { getSharedPreferences(prefsName, Context.MODE_PRIVATE) }
            val isFirstLaunch by remember { mutableStateOf(prefs.getBoolean(firstLaunchKey, true)) }
            val isDarkTheme by remember { mutableStateOf(prefs.getBoolean(AppPrefs.KEY_DARK_THEME, false)) }
            SmartFinanceTheme(darkTheme = isDarkTheme) {

                // After a process death (not a rotation) the restored back stack can be
                // invalid and Navigation-Compose throws "Restoring the Navigation back
                // stack failed". Detect that case and start on a fresh controller instead
                // of restoring. Rotation (wasConfigChange) still restores normally.
                val processDeathRestore = savedInstanceState != null && !wasConfigChange
                val navController: NavHostController =
                    if (processDeathRestore) {
                        // Fresh controller (navigators registered, NOT restored from
                        // saved state) - avoids the Navigation back-stack restore crash.
                        remember {
                            val c = NavHostController(applicationContext)
                            val p = c.navigatorProvider
                            p.addNavigator(ComposeNavigator())
                            p.addNavigator(DialogNavigator())
                            c
                        }
                    } else {
                        rememberNavController() // normal (incl. rotation) restore
                    }
                val startDestination = if (isFirstLaunch) AppRoute.Onboarding.toString() else AppRoute.Dashboard.toString()

                NavHost(navController, startDestination = startDestination) {
                    composable(AppRoute.Dashboard.toString()) {
                        DashboardScreen(navController, hiltViewModel())
                    }
                    composable(AppRoute.Requirements.toString()) {
                        RequirementListScreen(navController, hiltViewModel())
                    }
                    composable(
                        route = "requirement_detail/{requirementId}/{isEdit}",
                        arguments = listOf(
                            androidx.navigation.navArgument("requirementId") { type = NavType.LongType },
                            androidx.navigation.navArgument("isEdit") { type = NavType.BoolType }
                        )
                    ) { backStackEntry ->
                        val requirementId = backStackEntry.arguments?.getLong("requirementId") ?: 0L
                        val isEdit = backStackEntry.arguments?.getBoolean("isEdit") ?: false
                        AddEditRequirementScreen(navController, hiltViewModel(), requirementId, isEdit)
                    }
                    composable(AppRoute.PlannerInputs.toString()) {
                        PlannerInputsScreen(navController, hiltViewModel())
                    }
                    composable(
                        route = "plan_results?planType={planType}&budget={budget}",
                        arguments = listOf(
                            androidx.navigation.navArgument("planType") { type = NavType.StringType },
                            androidx.navigation.navArgument("budget") { type = NavType.StringType; defaultValue = "-1" }
                        )
                    ) { backStackEntry ->
                        PlanResultsScreen(navController, hiltViewModel(), backStackEntry)
                    }
                    composable(
                        route = "purchase_confirmation?planType={planType}",
                        arguments = listOf(androidx.navigation.navArgument("planType") { type = NavType.StringType })
                    ) { backStackEntry ->
                        PurchaseConfirmationScreen(navController, hiltViewModel())
                    }
                    composable(AppRoute.History.toString()) {
                        HistoryScreen(navController, hiltViewModel())
                    }
                    composable(AppRoute.Settings.toString()) {
                        SettingsScreen(navController, hiltViewModel())
                    }
                    composable(AppRoute.MeetingPrep.toString()) {
                        PeopleListScreen(navController, hiltViewModel())
                    }
                    composable(
                        route = "person_points/{personId}",
                        arguments = listOf(androidx.navigation.navArgument("personId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val personId = backStackEntry.arguments?.getLong("personId") ?: 0L
                        PersonTalkingPointsScreen(personId, navController, hiltViewModel())
                    }
                    composable(AppRoute.Khatabook.toString()) {
                        PartyListScreen(navController, hiltViewModel())
                    }
                    composable(AppRoute.Expenses.toString()) {
                        ExpenseScreen(navController, hiltViewModel())
                    }
                    composable(
                        route = "khatabook_ledger/{partyId}",
                        arguments = listOf(androidx.navigation.navArgument("partyId") { type = NavType.LongType })
                    ) { backStackEntry ->
                        val partyId = backStackEntry.arguments?.getLong("partyId") ?: 0L
                        PartyLedgerScreen(partyId = partyId, navController = navController, viewModel = hiltViewModel())
                    }
                    composable(AppRoute.Onboarding.toString()) {
                        OnboardingScreen(navController, hiltViewModel())
                    }
                }
            }
        }
    }
}