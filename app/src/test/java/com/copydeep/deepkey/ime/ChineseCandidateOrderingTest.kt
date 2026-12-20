package com.copydeep.deepkey.ime

import org.junit.Assert.assertEquals
import org.junit.Test

class ChineseCandidateOrderingTest {

    @Test
    fun correctionsComeBeforePrimaryAndSecondaryEnglish() {
        val displayed = ChineseCandidateOrdering.displayed(
            corrections = listOf("我想"),
            primary = listOf("我只昂", "我只"),
            secondaryEnglish = listOf("woziang"),
        )
        assertEquals(listOf("我想", "我只昂", "我只", "woziang"), displayed)
    }

    @Test
    fun dedupeDropsCorrectionAlreadyShownInPrimary() {
        val corrections = ChineseCandidateOrdering.effectiveCorrections(
            corrections = listOf("什么", "神秘"),
            primary = listOf("森马", "什么"),
        )
        assertEquals(listOf("神秘"), corrections)
    }

    @Test
    fun selectionMapsCorrectionsThenPrimaryThenEnglish() {
        val c = 2
        val p = 3
        assertEquals(
            ChineseCandidateOrdering.Selection.Correction(0),
            ChineseCandidateOrdering.selectionAt(0, c, p),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.Correction(1),
            ChineseCandidateOrdering.selectionAt(1, c, p),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.Primary(0),
            ChineseCandidateOrdering.selectionAt(2, c, p),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.Primary(2),
            ChineseCandidateOrdering.selectionAt(4, c, p),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.English(0),
            ChineseCandidateOrdering.selectionAt(5, c, p),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.None,
            ChineseCandidateOrdering.selectionAt(-1, c, p),
        )
    }

    @Test
    fun noCorrectionsMapsPrimaryAtIndexZero() {
        assertEquals(
            ChineseCandidateOrdering.Selection.Primary(0),
            ChineseCandidateOrdering.selectionAt(0, correctionCount = 0, primaryCount = 4),
        )
        assertEquals(
            ChineseCandidateOrdering.Selection.English(1),
            ChineseCandidateOrdering.selectionAt(5, correctionCount = 0, primaryCount = 4),
        )
    }
}
