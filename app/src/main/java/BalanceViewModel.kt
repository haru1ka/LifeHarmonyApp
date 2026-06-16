package com.example.lifeharmonyapp

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.LessonBlock
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.LessonDetail
import com.example.lifeharmonyapp.com.example.lifeharmonyapp.data.model.Meditation
import com.example.lifeharmonyapp.data.AppDatabase
import com.example.lifeharmonyapp.data.model.Course
import com.example.lifeharmonyapp.data.model.Lesson
import com.example.lifeharmonyapp.data.model.WheelScore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BalanceViewModel : ViewModel() {

    var sectorsList: List<Sector> = mutableListOf(
        Sector("ОТНОШЕНИЯ", listOf("Насколько ваши текущие отношения (с партнером, семьей, друзьями) соответствуют тому уровню глубины и поддержки, \n" +
                "о котором вы мечтаете? \n" +
                "Вы больше вкладываете в отношения, чем получаете, или чувствуете гармоничный баланс?\n" +
                "Насколько легко и экологично вы разрешаете недопонимания и конфликты?"), "Она включает в себя дружеские, семейные, романтические и профессиональные контакты, основанные на чувствах, доверии и общих интересах. Эта сфера регулируется как личными нравственными принципами, так и общественными нормами, определяющими правила вежливости и заботы. Гармония в данной области напрямую влияет на психологическое благополучие человека и его ощущение счастья.", 7, -90f, R.drawable.ic_heart,iconWidthDp = 28, iconHeightDp = 28),
        Sector("ЛИЧНОСТНЫЙ РОСТ", listOf("Вы регулярно узнаете новое, что расширяет ваш кругозор? \n" +
                "Вы целенаправленно развиваете новые навыки или улучшаете старые? \n" +
                "Какие ваши сильные стороны и зоны роста? \n" +
                "Вы анализируете свои поступки и извлекаете из них уроки?\n" +
                "Вы чувствуете, что становитесь более осознанным \n" +
                "и эмоционально зрелым человеком?",), "Это постоянная работа над собой, совершенствование \n" +
                "своей личности, улучшение своих качеств. Чтобы достичь успеха в жизни, человеку необходимо сосредоточиться \n" +
                "на основных целях и желаниях. Для их осуществления нужно постоянно изучать что-то новое, неизвестное ранее, добывать нужную информацию. Все это включает в себя процесс саморазвития.", 7, -30f, R.drawable.ic_education_thin,iconWidthDp = 39, iconHeightDp = 28),
        Sector("ДУХОВНОСТЬ", listOf("Сколько времени в неделю вы выделяете на тишину \n" +
                "и внутренний диалог с собой?\n" +
                "Что для Вас является опорой, когда рушится всё вокруг?\n" +
                "Вы чаще чувствуете, что жизнь происходит с вами или что вы её создаёте?\n" +
                "Если убрать всё: работу, статус, отношения, кто останется?\n" +
                "\n" +
                "\n"), "Это область внутреннего мира человека, связанная с поиском смысла жизни, нравственных ориентиров и высших ценностей. Развитие в этой сфере помогает человеку обрести внутреннюю опору, гармонию и понимание своего места в мире. Работа над духовностью часто связана с самопознанием, рефлексией и стремлением выйти за пределы повседневных материальных забот.", 7, 30f, R.drawable.ic_yogi,iconWidthDp = 35, iconHeightDp = 28),
        Sector("ЯРКОСТЬ ЖИЗНИ", listOf("Когда вы в последний раз позволяли себе спонтанность \n" +
                "и выходить за рамки привычного расписания?\n" +
                "Вы чаще говорите \"да\" или \"нет\" новым возможностям, даже если они пугают?\n" +
                "Если бы вам остался жить один месяц, что бы вы добавили \n" +
                "в свою жизнь прямо сегодня?\n" +
                "\n" +
                "\n"), "Это сфера, отвечающая за насыщенность существования впечатлениями, эмоциями и ощущением полноты бытия. Она наполняет повседневность красками через новые впечатления, путешествия, творчество и моменты, от которых захватывает дух. Эта область тесно связана с умением замечать прекрасное в мелочах, выходить из рутины и позволять себе спонтанность. Именно яркость превращает череду событий в интересную историю, даря человеку чувство, что он живет не зря.", 7, 90f, R.drawable.ic_plane,iconWidthDp = 25, iconHeightDp = 28),
        Sector("КАРЬЕРА", listOf("Ваша работа забирает у вас силы или дает энергии?\n" +
                "Если убрать зарплату, занимались бы ты этим хотя бы месяц просто так?\n" +
                "Ты гордишься тем, чем занимаешься, когда рассказываешь об этом другим?\n" +
                "Ты видишь себя в этой сфере через 3 года или уже сейчас хочешь что-то менять?\n" +
                "\n"), "Эта сфера включает в себя не только выбор профессии и места работы, но и постоянное обучение, повышение квалификации и приобретение новых навыков. Важными аспектами здесь являются финансовая независимость, общественное признание и возможность влиять на окружающий мир через свои достижения. Построение карьеры требует баланса между амбициями, личными ценностями и умением выстраивать продуктивные отношения в коллективе.", 7, 150f, R.drawable.ic_money,iconWidthDp = 20, iconHeightDp = 28),
        Sector("ЗДОРОВЬЕ", listOf("Что в вашем образе жизни ты точно знаешь, что вредит здоровью, но продолжаешь это делать?\n" +
                "Когда вы в последний раз проходили профилактический чекап \n" +
                "и знаешь ли ты свои актуальные показатели? \n" +
                "Какие сигналы своего тела ты регулярно игнорируешь?\n" +
                "Сколько дней за последний месяц вы чувствовали себя  бодрым и полным сил?\n"), "Включает в себя физическое, ментальное, эмоциональное благополучие человека. Ее основу составляют регулярная физическая активность, сбалансированное питание и полноценный отдых для восстановления организма. Это профилактика заболеваний, управление стрессом и внимательное отношение к сигналам собственного тела. Инвестиции в эту сферу являются фундаментом для высокого качества жизни и реализации потенциала во всех остальных областях.", 7, 210f, R.drawable.ic_fitnes,iconWidthDp = 22, iconHeightDp = 32))

    private val _allCourses = androidx.lifecycle.MutableLiveData<List<Course>>(
        listOf(
            Course(
                id = "1",
                title = "Материализация",
                description = """Курс «Материализация» — это практикум по превращению идей в реальные результаты через работу с финансами, мышлением и временем.

Какую пользу получишь:
    • Избавишься от каши в голове: Поймешь, чего хочешь на самом деле, и как это измерить в деньгах.
    • Перестанешь сливать ресурсы: Научишься тратить время и энергию только на то, что ведет к цели.
    • Увидишь разницу между иллюзией и результатом: Получишь пошаговую схему, как «взять» желаемое из мира идей и принести в реальность.

Чему научишься:
    1. Деньги: Управлять личными финансами, перестать обесценивать свой труд, найти точки роста дохода.
    2. Мышление: Отловишь установки бедного человека («деньги — зло», «мне не дано») и заменишь их на стратегии богатого (фокус на возможностях, а не на ограничениях).
    3. Цели: Ставить цели так, чтобы они действительно сбывались (а не висали мертвым грузом в списке желаний).
    4. Время: Перестать прокрастинировать и научиться делать нужные вещи здесь и сейчас, не откладывая жизнь на потом.
Итог: Ты перестаешь быть «пассажиром» своей жизни и садишься за руль, настраивая навигатор на деньги, успех и нужные результаты.""",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                imageResId = R.drawable.sfera18,
                isApproved = true,
                listImageResId = R.drawable.course_1_list,
                detailImageResId = R.drawable.course_1_detail,
                lessons = listOf(
                    Lesson(id = "1","ЗАКОН ДЕНЕГ", isLocked = false, isCompleted = false),
                    Lesson(id = "2","Кто такой бедный человек?", isLocked = true,isCompleted = false),
                    Lesson(id = "3","ПРИВЫЧКИ БОГАТЫХ", isLocked = true,isCompleted = false),
                    Lesson(id = "4","Как вырасти в доходе?", isLocked = true,isCompleted = false),
                    Lesson(id = "5","Цели", isLocked = true,isCompleted = false),
                    Lesson(id = "6","Время", isLocked = true,isCompleted = false),
                    Lesson(id = "7","Ресурсы", isLocked = true,isCompleted = false))
            ),
            Course(
                id = "2",
                title = "Проверка",
                description = "...",
                sphereType = "ОТНОШЕНИЯ",
                imageResId = R.drawable.sfera18,
                isApproved = false,
                listImageResId = R.drawable.course_1_list,
                detailImageResId = R.drawable.course_1_detail
            ),
            Course(
                id = "3",
                title = "ЗДОРОВЬЕ",
                description = "Углубленный курс по проработке внутренних блоков и достижению целей...",
                sphereType = "ЗДОРОВЬЕ",
                imageResId = R.drawable.sfera18,
                isApproved = true,
                listImageResId = R.drawable.course_1_list,
                detailImageResId = R.drawable.course_1_detail
            ),
            Course(
                id = "4",
                title = "Рефрейминг",
                description = "-",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                imageResId = R.drawable.sfera18,
                isApproved = true,
                listImageResId = R.drawable.course_2_list,
                detailImageResId = R.drawable.course_1_detail
            )
        )
    )

    fun getLessonDetail(lessonId: String): LessonDetail {
        return when(lessonId) {
            "1" -> LessonDetail(
                id = "1",
                title = "ЗАКОН ДЕНЕГ",
                blocks = listOf(LessonBlock.Text("00:00 — Введение \n" +
                        "Как наилучшим образом изучать этот урок: подготовить конспект, выписывать пункты, думать о вреде игнорирования и пользе выполнения, планировать конкретные действия.\n" +
                        "\n" +
                        "(01:30-04:30) Блок 1: Закон ответственности)\n" +
                        "(04:30-07:00) Блок 2: Закон ценности\n" +
                        "(07:00-09:30) Блок 3: Закон остатка\n" +
                        "(9:30-12:00) Блок 4: Закон окружения\n" +
                        "(12:00-14:00) Блок 5: Закон действия")),
                homework = "Пропиши, где ты безответственно относишься к жизни. \n" +
                        "Пропиши, откуда тебе нужно забрать ответсвенность. И возьми ответственность в свои руки."
            )

            "2" -> LessonDetail(
                id = "2",
                title = "Кто такой бедный человек?",
                blocks = listOf(LessonBlock.Text("Контент урока 2")),
                homework = "-"
            )

            else -> LessonDetail(
                id = lessonId,
                title = "Урок №$lessonId",
                blocks = emptyList(),
                homework = "-"
            )
        }
    }
    private val _allMeditations = MutableLiveData<List<Meditation>>(
        listOf(
            Meditation(
                id = "1",
                title = "Уверенность",
                durationMinutes = 12,
                imageResId = R.drawable.img_player,
                audioResId = R.raw.challenge1,
                description = "Эта практика помогает мягко и бережно восстановить контакт \n" +
                        "с внутренней силой, убрать барьеры, мешающие проявлять себя, \n" +
                        "и сформировать устойчивое состояние спокойной уверенности. Через дыхание, визуализацию и работу с телом вы научитесь опираться на себя даже в стрессовых ситуациях.\n" +
                        "\n" +
                        "Эта практика подойдет вам, если:\n" +
                        "   • Вы часто сомневаетесь в своих решениях и боитесь ошибиться.\n" +
                        "   • Вам трудно отстаивать личные границы и говорить «нет».\n" +
                        "   • Вы испытываете страх публичных выступлений или боитесь проявлять инициативу.\n" +
                        "   • Чувствуете, что ваша самооценка зависит от мнения окружающих.\n" +
                        "   • Хотите обрести внутреннюю опору и спокойствие перед важными событиями (переговоры, экзамены, свидания).\n" +
                        "   • Просто хотите чувствовать себя более целостно и устойчиво в повседневной жизни.\n" +
                        "\n" +
                        "После регулярной практики вы заметите, как:\n" +
                        "   • Голос становится тверже, а речь — увереннее.\n" +
                        "   • Уходит навязчивый страх осуждения.\n" +
                        "   • Появляется спокойное принятие себя со всеми достоинствами и несовершенствами.\n" +
                        "   • Вы легче принимаете решения и доверяете своей интуиции.\n",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                authorName = "ЛЮБОВЬ АФАНАСЬЕВА",
                authorAvatarResId = R.drawable.img_player
            ),
            Meditation(
                id = "2",
                title = "Я ВСЕ МОГУ",
                durationMinutes = 12,
                imageResId = R.drawable.img_meditation2,
                audioResId = R.raw.yoursong1,
                description = "Эта практика помогает мягко восстановить контакт с внутренней силой...",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                authorName = "ЛЮБОВЬ АФАНАСЬЕВА",
                authorAvatarResId = R.drawable.img_player
            )
        )
    )

    fun getMeditationsForSphere(sphereName: String): List<Meditation> {
        return _allMeditations.value?.filter { it.sphereType == sphereName } ?: emptyList()
    }
    fun getCourseById(courseId: String): Course? {
        return _allCourses.value?.find { it.id == courseId }
    }

    fun getApprovedCoursesForSphere(sphereName: String): List<Course> {
        return _allCourses.value?.filter {
            it.sphereType.uppercase() == sphereName.uppercase() && it.isApproved
        } ?: emptyList()
    }

    fun addNewCourseByModerator(course: Course) {
        val currentList = _allCourses.value?.toMutableList() ?: mutableListOf()
        currentList.add(course)
        _allCourses.value = currentList
    }
    fun startCourse(courseId: String) {
        val currentList = _allCourses.value?.map {
            if (it.id == courseId) it.copy(isStarted = true) else it
        }
        _allCourses.value = currentList
    }
    fun unlockAllLessons(courseId: String) {
        val courses = _allCourses.value.toMutableList()
        val index = courses.indexOfFirst { it.id == courseId }
        if (index != -1) {
            val course = courses[index]
            val newLessons = course.lessons.map { it.copy(isLocked = false) }
            courses[index] = course.copy(lessons = newLessons)
            _allCourses.value = courses
        }
    }

    fun updateLessonCompletion(courseId: String, lessonId: String, isCompleted: Boolean) {
        val currentCourses = _allCourses.value?.toMutableList() ?: return

        val courseIndex = currentCourses.indexOfFirst { it.id == courseId }
        if (courseIndex != -1) {
            val course = currentCourses[courseIndex]

            val updatedLessons = course.lessons.map { lesson ->
                if (lesson.id == lessonId) {
                    lesson.copy(isCompleted = isCompleted)
                } else {
                    lesson
                }
            }

            currentCourses[courseIndex] = course.copy(lessons = updatedLessons)

            _allCourses.value = currentCourses
        }
    }

    // НОВЫЙ МЕТОД ДЛЯ СОХРАНЕНИЯ ОЦЕНКИ В БД
    fun saveScoreToDb(context: Context, sphereName: String, newScore: Int) {
        // 1. Обновляем список в памяти (для мгновенного отображения в UI)
        sectorsList.find { it.title.equals(sphereName, true) }?.score = newScore

        // 2. Сохраняем в базу данных
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(context)

            // Теперь создаем объект только с тремя параметрами: categoryName, score, date
            val scoreEntity = WheelScore(
                categoryName = sphereName.uppercase(),
                score = newScore,
                date = System.currentTimeMillis() // Записываем текущее время
            )

            db.wheelDao().saveScores(listOf(scoreEntity))
        }
    }
}