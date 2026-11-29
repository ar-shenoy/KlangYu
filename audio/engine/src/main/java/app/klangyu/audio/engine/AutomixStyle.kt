package app.klangyu.audio.engine

enum class AutomixStyle {
    SUBTLE, SMOOTH, PARTY,
}

fun AutomixStyle.crossfadeSeconds(): Int = when (this) {
    AutomixStyle.SUBTLE -> 4
    AutomixStyle.SMOOTH -> 8
    AutomixStyle.PARTY -> 2
}
