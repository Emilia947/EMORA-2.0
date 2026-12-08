
package com.example.emora.data.courses

object EnglishCourseData {

    private const val COURSE_ID = "english"

    private fun module(
        level: CourseLevel,
        order: Int,
        title: String,
        description: String
    ): CourseModule {
        return CourseModule(
            id = "${level.code.lowercase()}_module_$order",
            courseId = "${COURSE_ID}_${level.code.lowercase()}",
            title = title,
            description = description,
            order = order,
            lessons = buildModuleLessons(level, order, "${level.code.lowercase()}_module_$order", title, description)
        )
    }

    /**
     * Создаёт три полноценных учебных занятия для каждого тематического модуля.
     * Уроки включают объяснение, примеры, лексику, грамматику и проверяемую практику.
     */
    private fun buildModuleLessons(
        level: CourseLevel,
        moduleOrder: Int,
        moduleId: String,
        title: String,
        description: String
    ): List<CourseLesson> {
        val lessonPlans = listOf(
            Triple("Основы темы: $title", "Ключевая лексика и базовые речевые модели", 1),
            Triple("Практика: $title", "Использование английского в реальных ситуациях", 2),
            Triple("Уверенное применение: $title", "Закрепление материала и самостоятельная речь", 3)
        )
        val vocab = vocabularyFor(title, level)
        val grammar = grammarFor(level)
        return lessonPlans.map { (lessonTitle, lessonDescription, lessonOrder) ->
            val lessonId = "${moduleId}_l$lessonOrder"
            val selected = vocab.drop((lessonOrder - 1) % 3).take(6).let {
                if (it.size >= 5) it else vocab.take(6)
            }
            val focus = when (lessonOrder) {
                1 -> "Изучи основные слова и выражения по теме «$title»."
                2 -> "Обрати внимание на контекст: одно и то же слово может использоваться в разных ситуациях."
                else -> "Старайся строить собственные фразы, сочетая новую лексику и грамматические конструкции."
            }
            val examples = selected.take(4).map { "${it.word} — ${it.translation}" }
            CourseLesson(
                id = lessonId,
                moduleId = moduleId,
                title = lessonTitle,
                description = lessonDescription,
                order = lessonOrder,
                estimatedMinutes = if (level.order <= 2) 12 else 18,
                theory = listOf(
                    LessonContentBlock(
                        heading = "Цель занятия",
                        text = "$focus Тема модуля: $description. После занятия ты сможешь узнавать и использовать ключевые выражения в понятном контексте.",
                        examples = examples
                    ),
                    LessonContentBlock(
                        heading = "Как применять материал",
                        text = "Сначала прочитай примеры, затем произнеси их вслух и попробуй заменить отдельные слова своими вариантами. Для уровня ${level.code} важно не только узнавать выражения, но и выбирать подходящий регистр общения.",
                        examples = listOf(
                            "I would like to learn more about this topic. — Я хотел(а) бы узнать об этой теме больше.",
                            "Could you give me an example? — Не могли бы вы привести пример?",
                            "It depends on the situation. — Это зависит от ситуации."
                        )
                    )
                ),
                vocabulary = selected,
                grammar = listOf(grammar),
                exercises = buildExercises(lessonId, title, selected, grammar, lessonOrder)
            )
        }
    }

    private fun vocabularyFor(title: String, level: CourseLevel): List<VocabularyItem> {
        val t = title.lowercase()
        val bank = when {
            "путеше" in t || "транспорт" in t -> listOf(
                VocabularyItem("journey", "/ˈdʒɜːrni/", "путешествие", "The journey takes two hours.", "Путешествие занимает два часа."),
                VocabularyItem("departure", "/dɪˈpɑːrtʃər/", "отправление", "The departure is at noon.", "Отправление в полдень."),
                VocabularyItem("destination", "/ˌdestɪˈneɪʃən/", "место назначения", "Our destination is London.", "Наш пункт назначения — Лондон."),
                VocabularyItem("luggage", "/ˈlʌɡɪdʒ/", "багаж", "Where is my luggage?", "Где мой багаж?"),
                VocabularyItem("book", "/bʊk/", "бронировать", "I'd like to book a room.", "Я хотел(а) бы забронировать номер."),
                VocabularyItem("platform", "/ˈplætfɔːrm/", "платформа", "The train leaves from platform three.", "Поезд отправляется с третьей платформы.")
            )
            "здоров" in t || "врач" in t -> listOf(
                VocabularyItem("symptom", "/ˈsɪmptəm/", "симптом", "A fever is a common symptom.", "Температура — распространённый симптом."),
                VocabularyItem("appointment", "/əˈpɔɪntmənt/", "приём, запись", "I have a doctor's appointment.", "У меня запись к врачу."),
                VocabularyItem("prescription", "/prɪˈskrɪpʃən/", "рецепт", "The doctor gave me a prescription.", "Врач выписал мне рецепт."),
                VocabularyItem("recover", "/rɪˈkʌvər/", "выздоравливать", "I hope you recover soon.", "Надеюсь, ты скоро поправишься."),
                VocabularyItem("pain", "/peɪn/", "боль", "I have a pain in my back.", "У меня болит спина."),
                VocabularyItem("treatment", "/ˈtriːtmənt/", "лечение", "The treatment takes a week.", "Лечение занимает неделю.")
            )
            "работ" in t || "карьер" in t || "професс" in t || "бизнес" in t || "профессион" in t -> listOf(
                VocabularyItem("career", "/kəˈrɪr/", "карьера", "She wants to build a career in design.", "Она хочет построить карьеру в дизайне."),
                VocabularyItem("colleague", "/ˈkɑːliːɡ/", "коллега", "I discussed it with a colleague.", "Я обсудил(а) это с коллегой."),
                VocabularyItem("deadline", "/ˈdedlaɪn/", "срок сдачи", "We must meet the deadline.", "Мы должны уложиться в срок."),
                VocabularyItem("negotiate", "/nɪˈɡoʊʃieɪt/", "вести переговоры", "They are negotiating a new contract.", "Они ведут переговоры о новом контракте."),
                VocabularyItem("responsibility", "/rɪˌspɑːnsəˈbɪləti/", "ответственность", "This is my responsibility.", "Это моя ответственность."),
                VocabularyItem("achievement", "/əˈtʃiːvmənt/", "достижение", "It was a major achievement.", "Это было важное достижение.")
            )
            "образован" in t || "академ" in t || "исслед" in t || "учёб" in t -> listOf(
                VocabularyItem("assignment", "/əˈsaɪnmənt/", "задание", "The assignment is due on Friday.", "Задание нужно сдать в пятницу."),
                VocabularyItem("research", "/ˈriːsɜːrtʃ/", "исследование", "The research supports this idea.", "Исследование подтверждает эту идею."),
                VocabularyItem("evidence", "/ˈevɪdəns/", "доказательство", "We need more evidence.", "Нам нужно больше доказательств."),
                VocabularyItem("lecture", "/ˈlektʃər/", "лекция", "The lecture was informative.", "Лекция была познавательной."),
                VocabularyItem("source", "/sɔːrs/", "источник", "Always check the source.", "Всегда проверяй источник."),
                VocabularyItem("evaluate", "/ɪˈvæljueɪt/", "оценивать", "We need to evaluate the results.", "Нам нужно оценить результаты.")
            )
            "еда" in t || "ресторан" in t -> listOf(
                VocabularyItem("menu", "/ˈmenjuː/", "меню", "Could I see the menu?", "Можно посмотреть меню?"),
                VocabularyItem("order", "/ˈɔːrdər/", "заказывать; заказ", "Are you ready to order?", "Вы готовы сделать заказ?"),
                VocabularyItem("ingredient", "/ɪnˈɡriːdiənt/", "ингредиент", "What are the ingredients?", "Какие здесь ингредиенты?"),
                VocabularyItem("bill", "/bɪl/", "счёт", "Could we have the bill?", "Можно нам счёт?"),
                VocabularyItem("delicious", "/dɪˈlɪʃəs/", "вкусный", "The soup is delicious.", "Суп очень вкусный."),
                VocabularyItem("recommend", "/ˌrekəˈmend/", "рекомендовать", "What would you recommend?", "Что вы порекомендуете?")
            )
            "технолог" in t || "медиа" in t -> listOf(
                VocabularyItem("device", "/dɪˈvaɪs/", "устройство", "This device is easy to use.", "Этим устройством легко пользоваться."),
                VocabularyItem("feature", "/ˈfiːtʃər/", "функция, особенность", "The app has a useful feature.", "В приложении есть полезная функция."),
                VocabularyItem("privacy", "/ˈpraɪvəsi/", "конфиденциальность", "Privacy matters online.", "Конфиденциальность важна в интернете."),
                VocabularyItem("reliable", "/rɪˈlaɪəbəl/", "надёжный", "We need reliable information.", "Нам нужна надёжная информация."),
                VocabularyItem("update", "/ˈʌpdeɪt/", "обновление; обновлять", "Install the latest update.", "Установи последнее обновление."),
                VocabularyItem("access", "/ˈækses/", "доступ", "You need access to the file.", "Тебе нужен доступ к файлу.")
            )
            "эколог" in t || "природ" in t || "погод" in t -> listOf(
                VocabularyItem("environment", "/ɪnˈvaɪrənmənt/", "окружающая среда", "We should protect the environment.", "Мы должны защищать окружающую среду."),
                VocabularyItem("waste", "/weɪst/", "отходы; тратить впустую", "Try to reduce plastic waste.", "Старайся сокращать пластиковые отходы."),
                VocabularyItem("renewable", "/rɪˈnuːəbəl/", "возобновляемый", "Solar power is renewable.", "Солнечная энергия возобновляемая."),
                VocabularyItem("climate", "/ˈklaɪmət/", "климат", "The climate is changing.", "Климат меняется."),
                VocabularyItem("resource", "/ˈriːsɔːrs/", "ресурс", "Water is a valuable resource.", "Вода — ценный ресурс."),
                VocabularyItem("sustainable", "/səˈsteɪnəbəl/", "устойчивый", "We need sustainable solutions.", "Нам нужны устойчивые решения.")
            )
            else -> listOf(
                VocabularyItem("issue", "/ˈɪʃuː/", "вопрос, проблема", "We should discuss this issue.", "Нам следует обсудить этот вопрос."),
                VocabularyItem("approach", "/əˈproʊtʃ/", "подход", "This approach works well.", "Этот подход хорошо работает."),
                VocabularyItem("consider", "/kənˈsɪdər/", "рассматривать, учитывать", "Consider all the options.", "Рассмотри все варианты."),
                VocabularyItem("improve", "/ɪmˈpruːv/", "улучшать", "Practice helps you improve.", "Практика помогает тебе совершенствоваться."),
                VocabularyItem("specific", "/spəˈsɪfɪk/", "конкретный", "Can you give a specific example?", "Можешь привести конкретный пример?"),
                VocabularyItem("achieve", "/əˈtʃiːv/", "достигать", "You can achieve your goal.", "Ты можешь достичь своей цели.")
            )
        }
        return if (level.order <= 2) bank.mapIndexed { i, item ->
            if (level == CourseLevel.A1) item else item
        } else bank
    }

    private fun grammarFor(level: CourseLevel): GrammarRule = when (level) {
        CourseLevel.A1 -> GrammarRule("Present Simple и базовый порядок слов", "В утвердительном предложении используется порядок Subject + Verb + Object. В Present Simple после he, she, it к глаголу обычно добавляется -s. Вопросы строятся с do/does.", listOf("I work every day.", "She works in a bank.", "Do you speak English?"), listOf("Я работаю каждый день.", "Она работает в банке.", "Ты говоришь по-английски?"))
        CourseLevel.A2 -> GrammarRule("Past Simple и способы говорить о будущем", "Past Simple описывает завершённые действия в прошлом. Для регулярных глаголов добавляется -ed; неправильные формы нужно запоминать. Для планов часто используется be going to.", listOf("We visited Rome last year.", "She went home early.", "I'm going to study tonight."), listOf("Мы посетили Рим в прошлом году.", "Она рано пошла домой.", "Я собираюсь заниматься сегодня вечером."))
        CourseLevel.B1 -> GrammarRule("Present Perfect и условные предложения", "Present Perfect образуется have/has + past participle и связывает прошлый опыт с настоящим. First Conditional описывает реальное возможное условие: if + Present Simple, will + verb.", listOf("I have worked here for two years.", "If it rains, we will stay inside.", "Have you ever tried sushi?"), listOf("Я работаю здесь два года.", "Если пойдёт дождь, мы останемся внутри.", "Ты когда-нибудь пробовал(а) суши?"))
        CourseLevel.B2 -> GrammarRule("Пассивный залог и сложные конструкции", "Passive Voice образуется формой be + Past Participle. Он используется, когда важнее действие или результат, чем исполнитель. Сложные связки помогают точно выражать аргументы.", listOf("The report was published yesterday.", "The issue is being discussed.", "Despite the delay, we finished the project."), listOf("Отчёт был опубликован вчера.", "Вопрос сейчас обсуждается.", "Несмотря на задержку, мы завершили проект."))
        CourseLevel.C1 -> GrammarRule("Инверсия и формальный регистр", "В формальной речи используются точные связки и сложные структуры. После отрицательных или ограничительных наречий в начале предложения возможна инверсия: auxiliary + subject + verb.", listOf("Rarely have we seen such results.", "Not only did she explain the issue, but she also proposed a solution.", "The findings indicate a significant trend."), listOf("Редко мы видели такие результаты.", "Она не только объяснила проблему, но и предложила решение.", "Результаты указывают на значимую тенденцию."))
        CourseLevel.C2 -> GrammarRule("Нюансы модальности и смысловые оттенки", "На продвинутом уровне важно различать степень уверенности, дистанцию и отношение говорящего. Modal perfect выражает предположения о прошлом: must have, might have, can't have.", listOf("She must have overlooked the detail.", "They might have misunderstood the brief.", "He can't have known about the change."), listOf("Вероятно, она упустила эту деталь.", "Возможно, они неправильно поняли задачу.", "Он не мог знать об изменении."))
    }

    private fun buildExercises(
        lessonId: String,
        topic: String,
        vocabulary: List<VocabularyItem>,
        grammar: GrammarRule,
        lessonOrder: Int
    ): List<CourseExercise> {
        val word = vocabulary.first()
        val second = vocabulary.getOrElse(1) { vocabulary.first() }
        val third = vocabulary.getOrElse(2) { vocabulary.first() }
        val distractors = listOf("случайный предмет", "быстро", "вчера")
        return listOf(
            CourseExercise("${lessonId}_q1", ExerciseType.SINGLE_CHOICE, "Выбери правильный перевод", "Что означает “${word.word}” в теме «$topic»?", listOf(word.translation, distractors[0], distractors[1], distractors[2]), listOf(word.translation), "“${word.word}” означает «${word.translation}»."),
            CourseExercise("${lessonId}_q2", ExerciseType.SINGLE_CHOICE, "Выбери английское слово", "Как сказать по-английски: «${second.translation}»?", listOf(second.word, third.word, "yesterday", "perhaps"), listOf(second.word), "Правильный вариант: ${second.word}."),
            CourseExercise("${lessonId}_q3", ExerciseType.SINGLE_CHOICE, "Выбери корректную конструкцию", "Какое предложение грамматически корректно?", listOf(grammar.examples[0], "She work every days.", "I am agree with it.", "He don't know."), listOf(grammar.examples[0]), "Обрати внимание на правило «${grammar.title}»."),
            CourseExercise("${lessonId}_q4", ExerciseType.SINGLE_CHOICE, "Проверь понимание", "Как лучше поступить при изучении новой темы «$topic»?", listOf("Использовать слова в контексте и повторять их", "Учить только написание без значения", "Пропускать примеры", "Не проверять понимание"), listOf("Использовать слова в контексте и повторять их"), "Контекст и активное использование помогают закрепить лексику.")
        )
    }

    // ==================================================
    // ВСЕ КУРСЫ
    // ==================================================

    val courses: List<LearningCourse> by lazy {
        listOf(
            LearningCourse(
                id = "english_a1",
                level = CourseLevel.A1,
                title = "Английский A1",
                description = "Начальный уровень английского языка",
                icon = "🌱",
                modules = a1Modules
            ),
            LearningCourse(
                id = "english_a2",
                level = CourseLevel.A2,
                title = "Английский A2",
                description = "Элементарное повседневное общение",
                icon = "🌿",
                modules = a2Modules
            ),
            LearningCourse(
                id = "english_b1",
                level = CourseLevel.B1,
                title = "Английский B1",
                description = "Самостоятельное общение",
                icon = "🌳",
                modules = b1Modules
            ),
            LearningCourse(
                id = "english_b2",
                level = CourseLevel.B2,
                title = "Английский B2",
                description = "Уверенное владение языком",
                icon = "⭐",
                modules = b2Modules
            ),
            LearningCourse(
                id = "english_c1",
                level = CourseLevel.C1,
                title = "Английский C1",
                description = "Продвинутый английский",
                icon = "🏆",
                modules = c1Modules
            ),
            LearningCourse(
                id = "english_c2",
                level = CourseLevel.C2,
                title = "Английский C2",
                description = "Практически свободное владение",
                icon = "👑",
                modules = c2Modules
            )
        )
    }

    fun getCourse(level: CourseLevel): LearningCourse? {
        return courses.firstOrNull { it.level == level }
    }

    fun getCourseById(id: String): LearningCourse? {
        return courses.firstOrNull { it.id == id }
    }

    // ==================================================
    // A1 — BEGINNER
    // ==================================================

    private val a1Modules by lazy {
        listOf(
            CourseModule(
                id = "a1_module_1",
                courseId = "english_a1",
                title = "Первые шаги",
                description = "Алфавит, произношение и приветствия",
                order = 1,
                lessons = a1Module1Lessons
            ),
            module(
                CourseLevel.A1, 2,
                "Знакомство",
                "Имя, возраст, страна и национальность"
            ),
            module(
                CourseLevel.A1, 3,
                "Числа и время",
                "Числа, даты, дни недели и часы"
            ),
            module(
                CourseLevel.A1, 4,
                "Моя семья",
                "Родственники, друзья и описание людей"
            ),
            module(
                CourseLevel.A1, 5,
                "Мой дом",
                "Комнаты, мебель и предметы быта"
            ),
            module(
                CourseLevel.A1, 6,
                "Еда и напитки",
                "Продукты, напитки и заказ в кафе"
            ),
            module(
                CourseLevel.A1, 7,
                "Мой город",
                "Места, транспорт и направления"
            ),
            module(
                CourseLevel.A1, 8,
                "Покупки",
                "Одежда, цены и общение в магазине"
            ),
            module(
                CourseLevel.A1, 9,
                "Повседневная жизнь",
                "Распорядок дня и простые действия"
            ),
            module(
                CourseLevel.A1, 10,
                "Повторение A1",
                "Закрепление материала и итоговая проверка"
            )
        )
    }

    // ==================================================
    // A2 — ELEMENTARY
    // ==================================================

    private val a2Modules by lazy {
        listOf(
            module(CourseLevel.A2, 1, "Повседневные дела", "Привычки и распорядок дня"),
            module(CourseLevel.A2, 2, "Путешествия", "Билеты, гостиницы и транспорт"),
            module(CourseLevel.A2, 3, "Здоровье", "Самочувствие, симптомы и врач"),
            module(CourseLevel.A2, 4, "Внешность и характер", "Описание людей"),
            module(CourseLevel.A2, 5, "Рестораны", "Заказ еды и общение с персоналом"),
            module(CourseLevel.A2, 6, "Погода и природа", "Погодные условия и окружающий мир"),
            module(CourseLevel.A2, 7, "Прошедшие события", "Past Simple и рассказы о прошлом"),
            module(CourseLevel.A2, 8, "Планы на будущее", "Будущие события и договорённости"),
            module(CourseLevel.A2, 9, "Сравнения", "Степени сравнения прилагательных"),
            module(CourseLevel.A2, 10, "Повторение A2", "Практика и итоговая проверка")
        )
    }

    // ==================================================
    // B1 — INTERMEDIATE
    // ==================================================

    private val b1Modules by lazy {
        listOf(
            module(CourseLevel.B1, 1, "Жизненный опыт", "Опыт, достижения и события"),
            module(CourseLevel.B1, 2, "Образование", "Учёба, экзамены и навыки"),
            module(CourseLevel.B1, 3, "Карьера", "Работа, профессии и собеседования"),
            module(CourseLevel.B1, 4, "Путешествия и культура", "Страны, традиции и впечатления"),
            module(CourseLevel.B1, 5, "Общество", "Отношения и социальные вопросы"),
            module(CourseLevel.B1, 6, "Новости и медиа", "Источники информации и события"),
            module(CourseLevel.B1, 7, "Технологии", "Цифровая жизнь и инновации"),
            module(CourseLevel.B1, 8, "Условные предложения", "Основные типы Conditionals"),
            module(CourseLevel.B1, 9, "Мнение и аргументы", "Выражение позиции и дискуссии"),
            module(CourseLevel.B1, 10, "Повторение B1", "Комплексная языковая практика")
        )
    }

    // ==================================================
    // B2 — UPPER-INTERMEDIATE
    // ==================================================

    private val b2Modules by lazy {
        listOf(
            module(CourseLevel.B2, 1, "Современное общество", "Актуальные социальные проблемы"),
            module(CourseLevel.B2, 2, "Бизнес и переговоры", "Деловая коммуникация"),
            module(CourseLevel.B2, 3, "Наука и технологии", "Научные открытия и исследования"),
            module(CourseLevel.B2, 4, "Культура и искусство", "Искусство, литература и кино"),
            module(CourseLevel.B2, 5, "Экология", "Окружающая среда и устойчивое развитие"),
            module(CourseLevel.B2, 6, "Фразовые глаголы", "Распространённые phrasal verbs"),
            module(CourseLevel.B2, 7, "Сложная грамматика", "Пассивный залог и сложные конструкции"),
            module(CourseLevel.B2, 8, "Письменная аргументация", "Эссе и формальные тексты"),
            module(CourseLevel.B2, 9, "Публичные выступления", "Презентации и дебаты"),
            module(CourseLevel.B2, 10, "Повторение B2", "Продвинутая практика")
        )
    }

    // ==================================================
    // C1 — ADVANCED
    // ==================================================

    private val c1Modules by lazy {
        listOf(
            module(CourseLevel.C1, 1, "Академический английский", "Лексика и академический стиль"),
            module(CourseLevel.C1, 2, "Профессиональная речь", "Рабочая коммуникация"),
            module(CourseLevel.C1, 3, "Политика и экономика", "Общественные и экономические процессы"),
            module(CourseLevel.C1, 4, "Психология и философия", "Абстрактные понятия и дискуссии"),
            module(CourseLevel.C1, 5, "Анализ текстов", "Интерпретация сложных материалов"),
            module(CourseLevel.C1, 6, "Стилистика", "Регистр, тон и выразительность"),
            module(CourseLevel.C1, 7, "Идиомы и оттенки значений", "Нюансы английской лексики"),
            module(CourseLevel.C1, 8, "Академическое письмо", "Исследования и аргументированные тексты"),
            module(CourseLevel.C1, 9, "Дебаты и презентации", "Сложная устная коммуникация"),
            module(CourseLevel.C1, 10, "Повторение C1", "Комплексная проверка навыков")
        )
    }

    // ==================================================
    // C2 — PROFICIENCY
    // ==================================================

    private val c2Modules by lazy {
        listOf(
            module(CourseLevel.C2, 1, "Тонкости грамматики", "Редкие и сложные грамматические конструкции"),
            module(CourseLevel.C2, 2, "Лексическая точность", "Точный выбор слов и выражений"),
            module(CourseLevel.C2, 3, "Идиомы и культура", "Культурные отсылки и устойчивые выражения"),
            module(CourseLevel.C2, 4, "Юмор и подтекст", "Ирония, сарказм и скрытые смыслы"),
            module(CourseLevel.C2, 5, "Литература", "Анализ сложных художественных текстов"),
            module(CourseLevel.C2, 6, "Исследования", "Академические материалы и аргументация"),
            module(CourseLevel.C2, 7, "Профессиональные дискуссии", "Сложные переговоры и обсуждения"),
            module(CourseLevel.C2, 8, "Перевод и интерпретация", "Передача смысла и стилистики"),
            module(CourseLevel.C2, 9, "Риторика", "Убедительная речь и стилистические приёмы"),
            module(CourseLevel.C2, 10, "Итоговая аттестация", "Комплексная проверка владения языком")
        )
    }

    // ==================================================
    // A1 — MODULE 1: FIRST STEPS
    // ==================================================

    private val a1Module1Lessons by lazy {
        listOf(

            // УРОК 1. АНГЛИЙСКИЙ АЛФАВИТ

            CourseLesson(
                id = "a1_m1_l1",
                moduleId = "a1_module_1",
                title = "Английский алфавит",
                description = "Знакомство с буквами и их названиями",
                order = 1,
                estimatedMinutes = 12,

                theory = listOf(
                    LessonContentBlock(
                        heading = "Английский алфавит",
                        text = "В английском языке 26 букв. " +
                                "Они делятся на гласные и согласные.",
                        examples = listOf(
                            "Vowels: A, E, I, O, U",
                            "Consonants: B, C, D, F, G"
                        )
                    ),
                    LessonContentBlock(
                        heading = "Названия букв",
                        text = "Название буквы и звук, который она передаёт в слове, " +
                                "не всегда совпадают. Поэтому важно различать алфавит " +
                                "и произношение слов.",
                        examples = listOf(
                            "A — /eɪ/",
                            "B — /biː/",
                            "C — /siː/",
                            "D — /diː/",
                            "E — /iː/"
                        )
                    )
                ),

                vocabulary = listOf(
                    VocabularyItem("alphabet", "/ˈælfəbet/", "алфавит"),
                    VocabularyItem("letter", "/ˈletər/", "буква"),
                    VocabularyItem("vowel", "/ˈvaʊəl/", "гласная"),
                    VocabularyItem("consonant", "/ˈkɑːnsənənt/", "согласная"),
                    VocabularyItem("word", "/wɜːrd/", "слово")
                ),

                grammar = emptyList(),

                exercises = listOf(
                    CourseExercise(
                        id = "a1_m1_l1_q1",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери правильный ответ",
                        question = "Сколько букв в английском алфавите?",
                        options = listOf("24", "26", "28", "32"),
                        correctAnswers = listOf("26"),
                        explanation = "В английском алфавите 26 букв."
                    ),
                    CourseExercise(
                        id = "a1_m1_l1_q2",
                        type = ExerciseType.MULTIPLE_CHOICE,
                        instruction = "Выбери все гласные буквы",
                        question = "Which letters are vowels?",
                        options = listOf("A", "B", "E", "G", "I", "O", "U"),
                        correctAnswers = listOf("A", "E", "I", "O", "U"),
                        explanation = "Основные гласные буквы: A, E, I, O, U."
                    )
                )
            ),

            // УРОК 2. ПРИВЕТСТВИЯ

            CourseLesson(
                id = "a1_m1_l2",
                moduleId = "a1_module_1",
                title = "Приветствия",
                description = "Как здороваться и прощаться",
                order = 2,
                estimatedMinutes = 10,

                theory = listOf(
                    LessonContentBlock(
                        heading = "Приветствия",
                        text = "В английском языке есть нейтральные, " +
                                "неформальные и более официальные приветствия.",
                        examples = listOf(
                            "Hello! — Здравствуйте!",
                            "Hi! — Привет!",
                            "Good morning! — Доброе утро!",
                            "Good afternoon! — Добрый день!",
                            "Good evening! — Добрый вечер!"
                        )
                    ),
                    LessonContentBlock(
                        heading = "Прощание",
                        text = "Для завершения разговора используются разные выражения.",
                        examples = listOf(
                            "Goodbye! — До свидания!",
                            "Bye! — Пока!",
                            "See you! — До встречи!",
                            "See you later! — Увидимся позже!"
                        )
                    )
                ),

                vocabulary = listOf(
                    VocabularyItem("hello", "/həˈloʊ/", "здравствуйте"),
                    VocabularyItem("hi", "/haɪ/", "привет"),
                    VocabularyItem("good morning", "", "доброе утро"),
                    VocabularyItem("good evening", "", "добрый вечер"),
                    VocabularyItem("goodbye", "/ˌɡʊdˈbaɪ/", "до свидания"),
                    VocabularyItem("see you", "", "до встречи")
                ),

                grammar = emptyList(),

                exercises = listOf(
                    CourseExercise(
                        id = "a1_m1_l2_q1",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери перевод",
                        question = "What does 'Good morning' mean?",
                        options = listOf(
                            "Добрый вечер",
                            "Доброе утро",
                            "До свидания",
                            "Спокойной ночи"
                        ),
                        correctAnswers = listOf("Доброе утро"),
                        explanation = "Good morning используется утром."
                    ),
                    CourseExercise(
                        id = "a1_m1_l2_q2",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери подходящее выражение",
                        question = "Как попрощаться с другом?",
                        options = listOf(
                            "Goodbye",
                            "Hello",
                            "Good morning",
                            "Hi"
                        ),
                        correctAnswers = listOf("Goodbye"),
                        explanation = "Goodbye означает «До свидания»."
                    )
                )
            ),

            // УРОК 3. ЗНАКОМСТВО

            CourseLesson(
                id = "a1_m1_l3",
                moduleId = "a1_module_1",
                title = "Знакомство и представление",
                description = "Как назвать своё имя и спросить имя другого человека",
                order = 3,
                estimatedMinutes = 12,

                theory = listOf(
                    LessonContentBlock(
                        heading = "Как представиться",
                        text = "Для знакомства можно использовать конструкцию " +
                                "My name is... или I'm...",
                        examples = listOf(
                            "My name is Anna. — Меня зовут Анна.",
                            "I'm Alex. — Я Алекс.",
                            "Nice to meet you. — Приятно познакомиться."
                        )
                    ),
                    LessonContentBlock(
                        heading = "Как спросить имя",
                        text = "Вопрос What is your name? используется, " +
                                "чтобы узнать имя собеседника.",
                        examples = listOf(
                            "What is your name? — Как тебя зовут?",
                            "What's your name? — Как тебя зовут? (краткая форма)",
                            "My name is Kate. — Меня зовут Кейт."
                        )
                    )
                ),

                vocabulary = listOf(
                    VocabularyItem("name", "/neɪm/", "имя"),
                    VocabularyItem("meet", "/miːt/", "встречать"),
                    VocabularyItem("nice", "/naɪs/", "приятный"),
                    VocabularyItem("your", "/jʊr/", "твой, ваш"),
                    VocabularyItem("my", "/maɪ/", "мой")
                ),

                grammar = listOf(
                    GrammarRule(
                        title = "Местоимения my и your",
                        explanation = "My означает «мой», а your — «твой» или «ваш».",
                        examples = listOf(
                            "My name is Anna.",
                            "What is your name?"
                        ),
                        translations = listOf(
                            "Меня зовут Анна.",
                            "Как тебя зовут?"
                        )
                    )
                ),

                exercises = listOf(
                    CourseExercise(
                        id = "a1_m1_l3_q1",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери правильный перевод",
                        question = "My name is Tom.",
                        options = listOf(
                            "Я живу в Томске",
                            "Меня зовут Том",
                            "Я люблю Тома",
                            "Это мой друг"
                        ),
                        correctAnswers = listOf("Меня зовут Том"),
                        explanation = "My name is... означает «Меня зовут...»."
                    ),
                    CourseExercise(
                        id = "a1_m1_l3_q2",
                        type = ExerciseType.FILL_GAP,
                        instruction = "Вставь пропущенное слово",
                        question = "What is ___ name?",
                        options = listOf("my", "your", "hello"),
                        correctAnswers = listOf("your"),
                        explanation = "Your означает «твой» или «ваш»."
                    )
                )
            ),

            // УРОК 4. САМОЧУВСТВИЕ

            CourseLesson(
                id = "a1_m1_l4",
                moduleId = "a1_module_1",
                title = "Как спросить о самочувствии",
                description = "Вопрос How are you? и ответы на него",
                order = 4,
                estimatedMinutes = 10,

                theory = listOf(
                    LessonContentBlock(
                        heading = "Вопрос о самочувствии",
                        text = "После приветствия часто спрашивают, " +
                                "как дела у собеседника.",
                        examples = listOf(
                            "How are you? — Как дела?",
                            "How are you doing? — Как поживаешь?",
                            "I'm fine. — У меня всё хорошо.",
                            "I'm good. — Всё хорошо."
                        )
                    ),
                    LessonContentBlock(
                        heading = "Возможные ответы",
                        text = "Ответ может быть положительным, нейтральным или отрицательным.",
                        examples = listOf(
                            "I'm great. — Отлично.",
                            "I'm okay. — Нормально.",
                            "I'm tired. — Я устал(а).",
                            "Not bad. — Неплохо."
                        )
                    )
                ),

                vocabulary = listOf(
                    VocabularyItem("fine", "/faɪn/", "хорошо"),
                    VocabularyItem("great", "/ɡreɪt/", "отлично"),
                    VocabularyItem("okay", "/ˌoʊˈkeɪ/", "нормально"),
                    VocabularyItem("tired", "/ˈtaɪərd/", "уставший"),
                    VocabularyItem("bad", "/bæd/", "плохой")
                ),

                grammar = listOf(
                    GrammarRule(
                        title = "Краткий ответ с I'm",
                        explanation = "I'm — сокращение от I am. " +
                                "Используется для описания своего состояния.",
                        examples = listOf(
                            "I'm fine.",
                            "I'm tired.",
                            "I'm great."
                        ),
                        translations = listOf(
                            "У меня всё хорошо.",
                            "Я устал(а).",
                            "Я в отличном настроении."
                        )
                    )
                ),

                exercises = listOf(
                    CourseExercise(
                        id = "a1_m1_l4_q1",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери перевод",
                        question = "How are you?",
                        options = listOf(
                            "Как тебя зовут?",
                            "Где ты живёшь?",
                            "Как дела?",
                            "Сколько тебе лет?"
                        ),
                        correctAnswers = listOf("Как дела?"),
                        explanation = "How are you? — стандартный вопрос о самочувствии."
                    ),
                    CourseExercise(
                        id = "a1_m1_l4_q2",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Выбери правильный ответ",
                        question = "How are you? — I'm...",
                        options = listOf(
                            "name",
                            "fine",
                            "morning",
                            "goodbye"
                        ),
                        correctAnswers = listOf("fine"),
                        explanation = "I'm fine — У меня всё хорошо."
                    )
                )
            ),

            // УРОК 5. ПЕРВЫЙ ДИАЛОГ

            CourseLesson(
                id = "a1_m1_l5",
                moduleId = "a1_module_1",
                title = "Первый диалог",
                description = "Объединяем приветствие, знакомство и прощание",
                order = 5,
                estimatedMinutes = 15,

                theory = listOf(
                    LessonContentBlock(
                        heading = "Пример диалога",
                        text = "Познакомимся с простым английским диалогом.",
                        examples = listOf(
                            "Anna: Hello!",
                            "Tom: Hi!",
                            "Anna: What's your name?",
                            "Tom: My name is Tom. And you?",
                            "Anna: I'm Anna. Nice to meet you!",
                            "Tom: Nice to meet you too!",
                            "Anna: Goodbye!",
                            "Tom: Bye!"
                        )
                    ),
                    LessonContentBlock(
                        heading = "Перевод диалога",
                        text = "Анна и Том знакомятся и прощаются.",
                        examples = listOf(
                            "Анна: Здравствуйте!",
                            "Том: Привет!",
                            "Анна: Как тебя зовут?",
                            "Том: Меня зовут Том. А тебя?",
                            "Анна: Я Анна. Приятно познакомиться!",
                            "Том: Мне тоже приятно познакомиться!",
                            "Анна: До свидания!",
                            "Том: Пока!"
                        )
                    )
                ),

                vocabulary = listOf(
                    VocabularyItem("and", "/ænd/", "и"),
                    VocabularyItem("too", "/tuː/", "тоже"),
                    VocabularyItem("hello", "", "привет"),
                    VocabularyItem("goodbye", "", "до свидания"),
                    VocabularyItem("meet", "", "встречать")
                ),

                grammar = listOf(
                    GrammarRule(
                        title = "Вопрос What's your name?",
                        explanation = "What's — сокращённая форма What is. " +
                                "And you? используется, чтобы задать тот же вопрос собеседнику.",
                        examples = listOf(
                            "What's your name?",
                            "And you?",
                            "Nice to meet you too!"
                        ),
                        translations = listOf(
                            "Как тебя зовут?",
                            "А тебя?",
                            "Мне тоже приятно познакомиться!"
                        )
                    )
                ),

                exercises = listOf(
                    CourseExercise(
                        id = "a1_m1_l5_q1",
                        type = ExerciseType.SINGLE_CHOICE,
                        instruction = "Проверь понимание диалога",
                        question = "What is the boy's name?",
                        options = listOf("Alex", "Tom", "John", "Mike"),
                        correctAnswers = listOf("Tom"),
                        explanation = "В диалоге Том говорит: My name is Tom."
                    ),
                    CourseExercise(
                        id = "a1_m1_l5_q2",
                        type = ExerciseType.WORD_ORDER,
                        instruction = "Составь предложение",
                        question = "Меня зовут Анна.",
                        options = listOf("name", "Anna", "My", "is"),
                        correctAnswers = listOf("My name is Anna."),
                        explanation = "Правильный порядок: My + name + is + Anna."
                    )
                )
            )
        )
    }
}
