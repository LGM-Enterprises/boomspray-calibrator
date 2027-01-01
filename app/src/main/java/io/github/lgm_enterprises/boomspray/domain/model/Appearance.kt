package io.github.lgm_enterprises.boomspray.domain.model

/** Whether the app is light, dark, or follows the phone. The name is saved, so don't rename an entry. */
enum class ThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System"),
    ;

    companion object {
        fun fromName(name: String?): ThemeMode = entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

/** The colour schemes to choose from. The name is saved, so don't rename an entry. */
enum class ThemeColour(val label: String) {
    PADDOCK_GREEN("Paddock Green"),
    CREEK_BLUE("Creek Blue"),
    EUCALYPTUS("Eucalyptus"),
    SADDLE("Saddle"),
    JACARANDA("Jacaranda"),
    GRAPHITE("Graphite"),
    ;

    companion object {
        fun fromName(name: String?): ThemeColour = entries.firstOrNull { it.name == name } ?: PADDOCK_GREEN
    }
}

data class Appearance(val mode: ThemeMode = ThemeMode.SYSTEM, val colour: ThemeColour = ThemeColour.PADDOCK_GREEN)
