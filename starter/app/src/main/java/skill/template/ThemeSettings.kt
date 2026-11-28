package skill.template

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class CornerStyle { SMALL, MEDIUM, LARGE }
enum class InterfaceDensity { COMPACT, NORMAL, COMFORTABLE }
enum class AppFont { SYSTEM, SANS, SERIF, MONOSPACE }

data class ThemeSettings(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val lightPalette: AppPalette = AppPalette.SKY,
    val darkPalette: AppPalette = AppPalette.SLATE_ROSE,
    val font: AppFont = AppFont.SERIF,
    val fontPercent: Int = 100,
    val corners: CornerStyle = CornerStyle.SMALL,
    val density: InterfaceDensity = InterfaceDensity.NORMAL,
    val expressiveMotion: Boolean = true
) {
    fun normalized() = copy(
        lightPalette = lightPalette.takeUnless { it.dark } ?: AppPalette.SKY,
        darkPalette = darkPalette.takeIf { it.dark } ?: AppPalette.SLATE_ROSE,
        font = AppFont.SERIF,
        corners = CornerStyle.SMALL,
        density = InterfaceDensity.NORMAL,
        expressiveMotion = true,
        fontPercent = fontPercent.coerceIn(85, 130)
    )
    fun isDark(systemDark: Boolean) = when(mode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    fun availablePalettes(systemDark: Boolean): List<AppPalette> =
        AppPalette.entries.filter { it.dark == isDark(systemDark) }

    // Update only the chosen palette family, preserving the other theme's preference.
    fun withPalette(choice: AppPalette): ThemeSettings =
        if (choice.dark) copy(darkPalette = choice) else copy(lightPalette = choice)

    fun palette(systemDark: Boolean): AppPalette {
        val safe = normalized()
        return if (safe.isDark(systemDark)) safe.darkPalette else safe.lightPalette
    }
}
