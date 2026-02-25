package edu.gvsu.cis.dyslexia


import kotlinx.serialization.Serializable

@Serializable
sealed class Route {
    @Serializable
    data object WordScreen
    @Serializable
    data object SettingsScreen
    @Serializable
    data object ListHistoryScreen
    @Serializable
    data class SelectedHistoryScreen(val index: Int)

}