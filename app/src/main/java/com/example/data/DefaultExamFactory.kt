package com.example.data

object DefaultExamFactory {

    fun createDefaultYarmoukExam(): ExamDocument {
        val questions = listOf(
            ExamQuestion(
                id = "q_tf_1",
                kind = QuestionKind.TRUE_FALSE,
                title = "ظلل الدائرة (ص) أمام العبارة الصحيحة، والدائرة (خ) أمام العبارة الخاطئة فيما يأتي:",
                marks = 5f,
                tfItems = listOf(
                    TrueFalseItem(
                        id = "tf_1",
                        text = "لا يكن أهلك أشقى الناس بك، نوع الأسلوب أمر.",
                        correctAnswer = false
                    ),
                    TrueFalseItem(
                        id = "tf_2",
                        text = "بئس الطعام الحرام «المخصوص بالذم هو الطعام».",
                        correctAnswer = false
                    ),
                    TrueFalseItem(
                        id = "tf_3",
                        text = "ما أدرك بالحواس ولم يؤخذ من غيره فهو اسم ذات.",
                        correctAnswer = true
                    ),
                    TrueFalseItem(
                        id = "tf_4",
                        text = "اسم الفاعل من سعى «ساعي».",
                        correctAnswer = false
                    ),
                    TrueFalseItem(
                        id = "tf_5",
                        text = "كاتب رسالة الغفران هو أبو العلاء المعري.",
                        correctAnswer = true
                    )
                ),
                modelAnswer = "ملاحظة: (ساعي) تُحذف ياؤها عند التنكير والرفع/الجر فتصير (ساعٍ)، والأسلوب في (لا يكن) نهي، والمخصوص بالذم (الحرام)."
            ),
            ExamQuestion(
                id = "q_mcq_2",
                kind = QuestionKind.MCQ,
                title = "اختر الإجابة الصحيحة بتظليل الدائرة المناسبة:",
                marks = 5f,
                mcqItems = listOf(
                    McqItem(
                        id = "mcq_1",
                        prompt = "اسم المفعول من بنى ............",
                        options = listOf("مبنا", "باني", "مبني", "كل ما سبق"),
                        correctOptionIndex = 2
                    ),
                    McqItem(
                        id = "mcq_2",
                        prompt = "مصدر تفانى ........",
                        options = listOf("متفاني", "تفانياً", "تفني", "كل ما سبق"),
                        correctOptionIndex = 1
                    ),
                    McqItem(
                        id = "mcq_3",
                        prompt = "كيفما اسم شرط للـ.........",
                        options = listOf("الحال", "الزمان", "المكان", "كل ما سبق"),
                        correctOptionIndex = 0
                    ),
                    McqItem(
                        id = "mcq_4",
                        prompt = "الكنز الذي يملكه الإنسان ورأس ماله الأثمن في هذه الحياة.........",
                        options = listOf("الوقت", "الزراعة", "الصناعة", "كل ما سبق"),
                        correctOptionIndex = 0
                    ),
                    McqItem(
                        id = "mcq_5",
                        prompt = "اللهم بارك لأمتي في.........",
                        options = listOf("مالها", "ولدها", "بكورها", "كل ما سبق"),
                        correctOptionIndex = 2
                    )
                )
            ),
            ExamQuestion(
                id = "q_essay_3",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 1f,
                prompt = "يمتاز الوقت بثلاث خصائص عظيمة اذكرها.",
                answerLinesCount = 2,
                modelAnswer = "سريع الانقضاء، وما مضى منه لا يعود ولا يُعوَّض، وهو أنفس ما يملكه الإنسان."
            ),
            ExamQuestion(
                id = "q_essay_4",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 1f,
                prompt = "ما العلاقة بين النهضة واستغلال الوقت؟",
                answerLinesCount = 2,
                modelAnswer = "علاقة طردية وثيقة؛ فلا نهضة حقيقية للأمم إلا بحسن تنظيم الوقت واستثماره في العمل والإنتاج والعلم."
            ),
            ExamQuestion(
                id = "q_fill_5",
                kind = QuestionKind.FILL_SUB,
                title = "",
                marks = 3f,
                prompt = "أكمل: على قدر أهل العزم ....................................................................",
                subQuestions = listOf(
                    SubQuestionItem(
                        id = "sq_5_a",
                        label = "أ",
                        prompt = "من القائل؟",
                        inlineAnswer = true,
                        modelAnswer = "أبو الطيب المتنبي."
                    ),
                    SubQuestionItem(
                        id = "sq_5_b",
                        label = "ب",
                        prompt = "علام يدل التقديم والتأخير في قوله (على قدر أهل العزم)؟",
                        inlineAnswer = false,
                        modelAnswer = "يفيد التخصيص والحصر وإبراز أهمية العزيمة والهمة في تحقيق المنجزات العظيمة."
                    )
                ),
                modelAnswer = "تأتي العزائمُ — وتأتي على قدر الكرامِ المكارمُ."
            ),
            ExamQuestion(
                id = "q_fill_6",
                kind = QuestionKind.FILL_SUB,
                title = "",
                marks = 1f,
                prompt = "أكمل: سيذكرني قومي ....................................................................",
                subQuestions = listOf(
                    SubQuestionItem(
                        id = "sq_6_a",
                        label = "أ",
                        prompt = "من القائل؟",
                        inlineAnswer = true,
                        modelAnswer = "أبو فراس الحمداني."
                    ),
                    SubQuestionItem(
                        id = "sq_6_b",
                        label = "ب",
                        prompt = "بم توحي كلمات البيت؟",
                        inlineAnswer = false,
                        modelAnswer = "توحي بالفخر والاعتزاز بالنفس وبالشجاعة والمروءة عند الشدائد."
                    )
                ),
                modelAnswer = "إذا جدَّ جدُّهمُ — وفي الليلةِ الظلماءِ يُفتقدُ البدرُ."
            ),
            ExamQuestion(
                id = "q_poem_7",
                kind = QuestionKind.POEM_VERSE,
                title = "",
                marks = 1f,
                poemVerse = "« اسميةٌ طلبيةٌ وبجامدٍ — وبما ولنْ وبقدْ وبالتسويفِ »",
                prompt = "علام يدل هذا البيت؟",
                answerLinesCount = 2,
                pageBreakBefore = true,
                modelAnswer = "يدل على المواضع السبعة التي يجب فيها اقتران جواب الشرط بالفاء."
            ),
            ExamQuestion(
                id = "q_essay_8",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 1f,
                prompt = "إن شاء الله بإنشاء السدود نحافظ على ثروتنا المائية، لماذا فُصلت (إن شاء) الأولى ووُصلت (إنشاء) الثانية؟",
                answerLinesCount = 2,
                modelAnswer = "الأولى مركبة من حرف الشرط (إنْ) والفعل الماضي (شاءَ) ففُصلت؛ والثانية مصدر الفعل الرباعي (أنشأَ) فكُتبت كلمة واحدة."
            ),
            ExamQuestion(
                id = "q_essay_9",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 1f,
                prompt = "يبذل الأعداء جهوداً لمنع الاكتفاء الذاتي. لتحويل الجملة إلى مبنية للمجهول نقول:",
                answerLinesCount = 2,
                modelAnswer = "تُبذَلُ جهودٌ لمنع الاكتفاء الذاتي."
            ),
            ExamQuestion(
                id = "q_essay_10",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 1f,
                prompt = "صحح الأخطاء الإملائية الآتية في العبارة:\n« ان الزراعه مهنتنا ستئدي للنهوظ بلوطن ».",
                answerLinesCount = 2,
                modelAnswer = "إنَّ الزراعةَ مهنتنا ستؤدي للنهوض بالوطن."
            ),
            ExamQuestion(
                id = "q_essay_11",
                kind = QuestionKind.ESSAY,
                title = "",
                marks = 0f,
                showMarksLabel = false,
                prompt = "أعرب الجملة الآتية إعراباً تاماً: « قُمْ للمعلّمِ ».",
                answerLinesCount = 3,
                modelAnswer = "قُمْ: فعل أمر مبني على السكون، والفاعل ضمير مستتر تقديره أنت. للمعلم: اللام حرف جر، المعلم اسم مجرور باللام وعلامة جره الكسرة الظاهرة."
            )
        )

        return ExamDocument(
            id = "default_yarmouk_arabic",
            metadata = ExamMetadata(targetTotalMarks = 20f),
            style = ExamStyle(
                themeId = ExamThemeId.ROYAL,
                autoThemePerModel = true,
                modelBThemeId = ExamThemeId.TEAL
            ),
            questions = questions,
            modelBConfig = ModelBConfig(
                shuffleQuestions = true,
                shuffleObjectiveItems = true,
                shuffleMcqOptions = false,
                reverseMode = true,
                seed = 2027L
            ),
            updatedAt = System.currentTimeMillis()
        )
    }
}
