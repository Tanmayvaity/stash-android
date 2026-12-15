package io.github.tanmayvaity.stash.navigation

import androidx.navigation3.runtime.NavKey

/**
 * Back stack rules: Links is always at the bottom; Categories and Settings sit directly on top
 * of it (so back returns to Links, as in the mockup), and other screens are pushed on top.
 */
fun MutableList<NavKey>.selectTopLevel(destination: TopLevelDestination) {
    clear()
    add(LinksRoute)
    if (destination != TopLevelDestination.Links) add(destination.route)
}

fun MutableList<NavKey>.push(route: NavKey) {
    if (lastOrNull() != route) add(route)
}

/** Pops the top screen; returns false when already at the start destination. */
fun MutableList<NavKey>.pop(): Boolean {
    if (size <= 1) return false
    removeAt(lastIndex)
    return true
}

/** The bottom bar tab to highlight, or null when the top screen hides the bar. */
fun List<NavKey>.currentTopLevel(): TopLevelDestination? =
    TopLevelDestination.entries.firstOrNull { it.route == lastOrNull() }
