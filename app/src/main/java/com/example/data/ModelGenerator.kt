package com.example.data

import kotlin.random.Random

/**
 * Rendered view of an exam for either Model A or Model B.
 * Keeps original teacher-authored ExamDocument completely immutable while generating Model B.
 */
data class RenderedExamVariant(
    val model: ExamModelType,
    val themeId: ExamThemeId,
    val questions: List<ExamQuestion>
)

data class ExamPageSlice(
    val pageIndex: Int,
    val totalPages: Int,
    val questions: List<IndexedQuestion>,
    val isFirstPage: Boolean,
    val isLastPage: Boolean
)

data class IndexedQuestion(
    val displayNumber: Int,
    val question: ExamQuestion
)

object ModelGenerator {

    /**
     * Generates Model A (canonical order) or Model B (deterministically shuffled/reversed)
     * without losing teacher edits. When MCQ options are shuffled, correctOptionIndex is remapped accurately.
     */
    fun generateVariant(document: ExamDocument, model: ExamModelType): RenderedExamVariant {
        val theme = document.effectiveThemeFor(model)
        if (model == ExamModelType.MODEL_A) {
            return RenderedExamVariant(
                model = ExamModelType.MODEL_A,
                themeId = theme,
                questions = document.questions
            )
        }

        val config = document.modelBConfig
        val rng = Random(config.seed)

        // Transform items inside each question first
        val transformed = document.questions.map { q ->
            when (q.kind) {
                QuestionKind.TRUE_FALSE -> {
                    val items = when {
                        config.reverseMode -> q.tfItems.reversed()
                        config.shuffleObjectiveItems -> q.tfItems.shuffled(rng)
                        else -> q.tfItems
                    }
                    q.copy(tfItems = items)
                }
                QuestionKind.MCQ -> {
                    val reorderedItems = when {
                        config.reverseMode -> q.mcqItems.reversed()
                        config.shuffleObjectiveItems -> q.mcqItems.shuffled(rng)
                        else -> q.mcqItems
                    }
                    val finalItems = if (config.shuffleMcqOptions) {
                        reorderedItems.map { item -> shuffleMcqOptionsPreservingAnswer(item, rng) }
                    } else {
                        reorderedItems
                    }
                    q.copy(mcqItems = finalItems)
                }
                else -> q
            }
        }

        val orderedQuestions = when {
            config.reverseMode -> reverseWithinPages(transformed)
            config.shuffleQuestions -> shuffleWithinObjectiveAndEssayGroups(transformed, rng)
            else -> transformed
        }

        return RenderedExamVariant(
            model = ExamModelType.MODEL_B,
            themeId = theme,
            questions = orderedQuestions
        )
    }

    private fun shuffleMcqOptionsPreservingAnswer(item: McqItem, rng: Random): McqItem {
        if (item.options.size <= 1) return item
        val indexed = item.options.mapIndexed { idx, text -> idx to text }
        // Keep "كل ما سبق" / "جميع ما سبق" at the end if present so questions stay academically valid!
        val lastIsAllAbove = indexed.last().second.contains("كل ما سبق") ||
            indexed.last().second.contains("جميع ما سبق") ||
            indexed.last().second.contains("لا شيء مما سبق")

        val shuffled = if (lastIsAllAbove && indexed.size > 2) {
            indexed.dropLast(1).shuffled(rng) + indexed.last()
        } else {
            indexed.shuffled(rng)
        }
        val newCorrectIdx = shuffled.indexOfFirst { it.first == item.correctOptionIndex }.coerceAtLeast(0)
        return item.copy(
            options = shuffled.map { it.second },
            correctOptionIndex = newCorrectIdx
        )
    }

    private fun reverseWithinPages(list: List<ExamQuestion>): List<ExamQuestion> {
        val page1 = mutableListOf<ExamQuestion>()
        val page2 = mutableListOf<ExamQuestion>()
        var onPage2 = false
        list.forEach { q ->
            if (q.pageBreakBefore) onPage2 = true
            if (onPage2) page2.add(q) else page1.add(q)
        }
        val p1Obj = page1.filter { it.kind == QuestionKind.TRUE_FALSE || it.kind == QuestionKind.MCQ }.reversed()
        val p1Rest = page1.filterNot { it.kind == QuestionKind.TRUE_FALSE || it.kind == QuestionKind.MCQ }.reversed()
        val p2Rev = page2.reversed().mapIndexed { i, q ->
            q.copy(pageBreakBefore = i == 0 && (p1Obj.isNotEmpty() || p1Rest.isNotEmpty()))
        }
        return p1Obj + p1Rest + p2Rev
    }

    private fun shuffleWithinObjectiveAndEssayGroups(list: List<ExamQuestion>, rng: Random): List<ExamQuestion> {
        // Keep explicit manual page breaks respected so page balance remains professional
        val groups = mutableListOf<MutableList<ExamQuestion>>()
        list.forEachIndexed { idx, q ->
            if (idx == 0 || q.pageBreakBefore) {
                groups.add(mutableListOf(q.copy(pageBreakBefore = idx > 0)))
            } else {
                groups.last().add(q.copy(pageBreakBefore = false))
            }
        }
        val result = mutableListOf<ExamQuestion>()
        groups.forEachIndexed { gIdx, group ->
            val obj = group.filter { it.kind == QuestionKind.TRUE_FALSE || it.kind == QuestionKind.MCQ }.shuffled(rng)
            val rest = group.filterNot { it.kind == QuestionKind.TRUE_FALSE || it.kind == QuestionKind.MCQ }.shuffled(rng)
            val combined = obj + rest
            combined.forEachIndexed { qIdx, q ->
                result.add(q.copy(pageBreakBefore = gIdx > 0 && qIdx == 0))
            }
        }
        return result
    }

    /**
     * Dynamically paginates questions onto A4 pages using weighted height estimation so no
     * question block ever splits across two pages, while respecting manual pageBreakBefore.
     */
    fun paginate(
        variant: RenderedExamVariant,
        metadata: ExamMetadata,
        style: ExamStyle
    ): List<ExamPageSlice> {
        if (variant.questions.isEmpty()) {
            return listOf(
                ExamPageSlice(
                    pageIndex = 0,
                    totalPages = 1,
                    questions = emptyList(),
                    isFirstPage = true,
                    isLastPage = true
                )
            )
        }

        // Base usable vertical units on an A4 sheet (approx 842pt height)
        val scale = style.fontSizeScale.coerceIn(0.8f, 1.3f)
        val firstPageBudget = (535f / scale) + (if (metadata.showAntiCheat) 0f else 26f)
        val nextPageBudget = 685f / scale
        val closingBannerWeight = if (metadata.showClosingBanner) 82f else 0f

        val pages = mutableListOf<MutableList<IndexedQuestion>>()
        var currentList = mutableListOf<IndexedQuestion>()
        var used = 0f

        variant.questions.forEachIndexed { idx, q ->
            val weight = estimateQuestionWeight(q)
            val budget = if (pages.isEmpty()) firstPageBudget else nextPageBudget
            val forceBreak = q.pageBreakBefore && currentList.isNotEmpty()
            val overflow = currentList.isNotEmpty() && (used + weight > budget)

            if (forceBreak || overflow) {
                pages.add(currentList)
                currentList = mutableListOf()
                used = 0f
            }
            currentList.add(IndexedQuestion(displayNumber = idx, question = q))
            used += weight
        }

        if (currentList.isNotEmpty()) {
            val budget = if (pages.isEmpty()) firstPageBudget else nextPageBudget
            // If closing banner alone would exceed budget, still keep it nicely or let renderer adjust spacing slightly
            pages.add(currentList)
            if (closingBannerWeight > 0f && used + closingBannerWeight > budget + 55f) {
                // Only add an extra page if massively over
                pages.add(mutableListOf())
            }
        }

        val total = pages.size
        return pages.mapIndexed { i, qs ->
            ExamPageSlice(
                pageIndex = i,
                totalPages = total,
                questions = qs,
                isFirstPage = i == 0,
                isLastPage = i == total - 1
            )
        }
    }

    private fun estimateQuestionWeight(q: ExamQuestion): Float {
        val header = 24f
        val body = when (q.kind) {
            QuestionKind.TRUE_FALSE -> 12f + (q.tfItems.size.coerceAtLeast(1) * 20f)
            QuestionKind.MCQ -> 12f + (q.mcqItems.size.coerceAtLeast(1) * 33f)
            QuestionKind.FILL_SUB -> {
                val promptLines = ((q.prompt.length / 72) + 1).coerceAtLeast(1)
                12f + promptLines * 17f + q.subQuestions.sumOf { sub ->
                    (if (sub.inlineAnswer) 20 else 32).toLong()
                }.toFloat()
            }
            QuestionKind.POEM_VERSE -> {
                val promptLines = ((q.prompt.length / 78) + 1).coerceAtLeast(1)
                34f + promptLines * 16f + (q.answerLinesCount * 16f)
            }
            QuestionKind.ESSAY -> {
                val promptLines = ((q.prompt.length / 78) + 1).coerceAtLeast(1) + q.prompt.count { it == '\n' }
                14f + promptLines * 16f + (q.answerLinesCount * 16f)
            }
        }
        return header + body + 9f
    }
}
