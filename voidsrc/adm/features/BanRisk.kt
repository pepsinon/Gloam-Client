package com.adm.features

/**
 * Features that can risk a Hypixel ban, shown in red in the module list and settings.
 * Data only: add module or setting names here; no logic changes needed.
 * Hover descriptions stay as the detailed warning.
 */
object BanRisk {
    @JvmField
    val RED: Int = 0xFFFF5555.toInt()

    /** Module names exactly as shown in the click GUI. */
    @JvmField
    val modules: Set<String> = setOf(
        "Terminal GUIs",   // solver restricts clicks to the right ones
        "Puzzles",         // "Block Wrong" settings cancel your clicks
        "Leap Menu",       // auto-clicks the leap head for you
        "Etherwarp",       // forwards the teleport before the server would
        "Legit Zpew",      // predicts and sends clicks from a predicted position
        "50 Ping Menus",   // replays container clicks for you
        "Block Instaclear",
        "Dungeonbreaker",  // speeds up block breaking
        "Refill",          // sends container clicks for you
    )

    /** Setting names (as shown in a module's settings list) that are risky on their own. */
    @JvmField
    val settings: Set<String> = setOf(
        "Full Map On Load",
        "Close Secret Chest Instantly",
    )

    @JvmStatic
    fun riskyModule(name: String): Boolean = name in modules

    @JvmStatic
    fun riskySetting(name: String): Boolean = name in settings
}
