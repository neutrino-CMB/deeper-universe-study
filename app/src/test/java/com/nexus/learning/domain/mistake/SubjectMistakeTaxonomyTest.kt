package com.nexus.learning.domain.mistake

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SubjectMistakeTaxonomyTest {
    @Test
    fun providesDistinctUsefulLabelsForCoreSubjects() {
        listOf("数学", "物理", "化学", "生物", "语文", "英语").forEach { subject ->
            val labels = SubjectMistakeTaxonomy.categories(subject)
            assertTrue("$subject should have subject-specific labels", labels.size >= 6)
            assertEquals(labels.size, labels.distinct().size)
        }
    }

    @Test
    fun unknownSubjectCanStillUseFreeformCategory() {
        assertTrue(SubjectMistakeTaxonomy.categories("其他").isEmpty())
    }
}
