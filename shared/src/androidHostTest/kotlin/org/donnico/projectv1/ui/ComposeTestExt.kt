package org.donnico.projectv1.ui

import androidx.compose.ui.test.junit4.ComposeContentTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText

/** Cantidad de nodos con ese texto exacto (0 si no existe), útil dentro de waitUntil. */
fun ComposeContentTestRule.onAllNodesWithTextCount(text: String): Int =
    onAllNodesWithText(text).fetchSemanticsNodes().size

fun ComposeContentTestRule.onAllNodesWithContentDescriptionCount(description: String): Int =
    onAllNodesWithContentDescription(description).fetchSemanticsNodes().size
