package com.lawfirm.manager.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Dashboard : Screen("dashboard")
    object CasesList : Screen("cases_list")
    object AddEditCase : Screen("add_edit_case?caseId={caseId}") {
        fun createRoute(caseId: Long = -1L) = "add_edit_case?caseId=$caseId"
    }
    object CaseDetails : Screen("case_details/{caseId}") {
        fun createRoute(caseId: Long) = "case_details/$caseId"
    }
    object DeadlineCalculator : Screen("deadline_calculator")
    object Settings : Screen("settings")
}
