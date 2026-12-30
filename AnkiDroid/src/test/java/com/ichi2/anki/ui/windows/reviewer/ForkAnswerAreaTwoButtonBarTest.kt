// SPDX-License-Identifier: GPL-3.0-or-later
package com.ichi2.anki.ui.windows.reviewer

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import anki.scheduler.CardAnswer.Rating
import com.ichi2.anki.RobolectricTest
import com.ichi2.compose.theme.AnkiDroidTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestParameterInjector
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import com.ichi2.anki.common.android.R as CommonR

/** Fork: Again | Good | Again in the new study screen */
@RunWith(RobolectricTestParameterInjector::class)
class ForkAnswerAreaTwoButtonBarTest : RobolectricTest() {
    @get:Rule
    val composeRule = createComposeRule()

    private val again get() = targetContext.getString(CommonR.string.ease_button_again)
    private val hard get() = targetContext.getString(CommonR.string.ease_button_hard)
    private val good get() = targetContext.getString(CommonR.string.ease_button_good)
    private val easy get() = targetContext.getString(CommonR.string.ease_button_easy)

    private fun setBar(
        twoButtonBar: Boolean = true,
        isAnswerShown: Boolean = true,
        onRatingClicked: (Rating) -> Unit = {},
    ) {
        composeRule.setContent {
            AnkiDroidTheme {
                AnswerArea(
                    isAnswerShown = isAnswerShown,
                    nextTimes = null,
                    onRatingClicked = onRatingClicked,
                    onShowAnswerClicked = {},
                    modifier = Modifier.testTag("answer_area"),
                    twoButtonBar = twoButtonBar,
                )
            }
        }
    }

    @Test
    fun `shows Again, Good, Again without Hard and Easy`() {
        setBar()

        assertEquals(2, composeRule.onAllNodesWithText(again).fetchSemanticsNodes().size)
        assertEquals(1, composeRule.onAllNodesWithText(good).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText(hard).fetchSemanticsNodes().size)
        assertEquals(0, composeRule.onAllNodesWithText(easy).fetchSemanticsNodes().size)
    }

    @Test
    fun `Good is twice as wide and sits between the two Agains`() {
        setBar()

        val agains = composeRule.onAllNodesWithText(again).fetchSemanticsNodes()
        val goodNode = composeRule.onNodeWithText(good).fetchSemanticsNode()
        val goodWidth = goodNode.size.width.toFloat()
        val againWidth = agains[0].size.width.toFloat()
        assertTrue(goodWidth / againWidth in 1.8f..2.2f, "widths: good=$goodWidth again=$againWidth")
        val lefts = agains.map { it.boundsInRoot.left }.sorted()
        assertTrue(lefts[0] < goodNode.boundsInRoot.left && goodNode.boundsInRoot.left < lefts[1])
    }

    @Test
    fun `both Again buttons answer Again`() {
        val ratings = mutableListOf<Rating>()
        setBar(onRatingClicked = { ratings += it })

        composeRule.onAllNodesWithText(again)[0].performClick()
        composeRule.onAllNodesWithText(again)[1].performClick()
        composeRule.onNodeWithText(good).performClick()

        assertEquals(listOf(Rating.AGAIN, Rating.AGAIN, Rating.GOOD), ratings)
    }

    @Test
    fun `bar is twice as tall`() {
        var twoButtonBar by mutableStateOf(false)
        composeRule.setContent {
            AnkiDroidTheme {
                AnswerArea(
                    isAnswerShown = false,
                    nextTimes = null,
                    onRatingClicked = {},
                    onShowAnswerClicked = {},
                    modifier = Modifier.testTag("answer_area"),
                    twoButtonBar = twoButtonBar,
                )
            }
        }
        val node = composeRule.onNodeWithTag("answer_area")
        val defaultHeight = node.fetchSemanticsNode().size.height

        twoButtonBar = true

        val height = node.fetchSemanticsNode().size.height
        // the bigger label can make the intrinsic height a bit taller than the default one
        assertTrue(height >= defaultHeight * 2, "heights: default=$defaultHeight bar=$height")
    }
}
