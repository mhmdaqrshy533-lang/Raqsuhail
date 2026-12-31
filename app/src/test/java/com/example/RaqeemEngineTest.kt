package com.example

import com.example.data.DefaultExamFactory
import com.example.data.ExamJsonSerializer
import com.example.data.ExamModelType
import com.example.data.ModelGenerator
import com.example.data.QuestionKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RaqeemEngineTest {

    @Test
    fun mcqOptionShufflePreservesCorrectAnswerText() {
        val base = DefaultExamFactory.createDefaultYarmoukExam().copy(
            modelBConfig = DefaultExamFactory.createDefaultYarmoukExam().modelBConfig.copy(
                reverseMode = false,
                shuffleQuestions = true,
                shuffleObjectiveItems = true,
                shuffleMcqOptions = true,
                seed = 999L
            )
        )
        val modelA = ModelGenerator.generateVariant(base, ExamModelType.MODEL_A)
        val modelB = ModelGenerator.generateVariant(base, ExamModelType.MODEL_B)

        val mcqA = modelA.questions.first { it.kind == QuestionKind.MCQ }.mcqItems.associate {
            it.id to it.options[it.correctOptionIndex]
        }
        val mcqB = modelB.questions.first { it.kind == QuestionKind.MCQ }.mcqItems.associate {
            it.id to it.options[it.correctOptionIndex]
        }
        assertEquals(mcqA, mcqB)
    }

    @Test
    fun jsonRoundTripPreservesMetadataAndQuestions() {
        val doc = DefaultExamFactory.createDefaultYarmoukExam()
        val json = ExamJsonSerializer.toJson(doc)
        val decoded = ExamJsonSerializer.fromJson(json).getOrThrow()

        assertEquals(doc.metadata.schoolName, decoded.metadata.schoolName)
        assertEquals(doc.metadata.academicYear, decoded.metadata.academicYear)
        assertEquals(doc.questions.size, decoded.questions.size)
        assertEquals(doc.computedTotalMarks, decoded.computedTotalMarks, 0.01f)
    }

    @Test
    fun defaultExamGeneratesTwoBalancedPages() {
        val doc = DefaultExamFactory.createDefaultYarmoukExam()
        val variantA = ModelGenerator.generateVariant(doc, ExamModelType.MODEL_A)
        val slices = ModelGenerator.paginate(variantA, doc.metadata, doc.style)
        assertTrue("Expected at least 2 pages for default exam", slices.size >= 2)
        assertEquals(doc.questions.size, slices.sumOf { it.questions.size })
    }
}
