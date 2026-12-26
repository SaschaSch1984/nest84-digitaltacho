package de.nest84.digitaltacho.settings

data class SettingsState(

    val showBackground: Boolean = true,

    val nightMode: Boolean = false,

    val analogMode: Boolean = false,

    val landscapeMode: Boolean = true,

    val backgroundUri: String? = null

)
