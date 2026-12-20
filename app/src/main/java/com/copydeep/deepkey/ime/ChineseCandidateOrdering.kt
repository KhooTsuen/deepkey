package com.copydeep.deepkey.ime

/**
 * Pure ordering and hit mapping for the Chinese candidate strip.
 *
 * Word-level corrections are shown first so they are never hidden behind the
 * long Rime candidate list. The mapping below is the single source of truth
 * for turning a tapped strip index back into a correction, a Rime primary
 * candidate, or a secondary English candidate.
 */
object ChineseCandidateOrdering {

    sealed interface Selection {
        data class Correction(val index: Int) : Selection
        data class Primary(val index: Int) : Selection
        data class English(val index: Int) : Selection
        data object None : Selection
    }

    /** Drop corrections that Rime already shows to avoid duplicate entries. */
    fun effectiveCorrections(
        corrections: List<String>,
        primary: List<String>,
    ): List<String> = corrections.filterNot { it in primary }

    fun displayed(
        corrections: List<String>,
        primary: List<String>,
        secondaryEnglish: List<String>,
    ): List<String> = effectiveCorrections(corrections, primary) + primary + secondaryEnglish

    fun selectionAt(
        index: Int,
        correctionCount: Int,
        primaryCount: Int,
    ): Selection {
        if (index < 0) return Selection.None
        if (index < correctionCount) return Selection.Correction(index)
        val primaryIndex = index - correctionCount
        if (primaryIndex < primaryCount) return Selection.Primary(primaryIndex)
        val englishIndex = primaryIndex - primaryCount
        return Selection.English(englishIndex)
    }
}
