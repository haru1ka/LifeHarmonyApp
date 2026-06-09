package com.example.lifeharmonyapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.lifeharmonyapp.data.AppDatabase
import com.example.lifeharmonyapp.data.model.Course
import com.example.lifeharmonyapp.data.model.WheelScore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BalanceViewModel(application: Application) : AndroidViewModel(application) {

    private val wheelDao = AppDatabase.getDatabase(application).wheelDao()

    var sectorsList: MutableList<Sector> = mutableListOf(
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
                "Сколько дней за последний месяц вы чувствовали себя  бодрым и полным сил?\n"), "Включает в себя физическое, ментальное, эмоциональное благополучие человека. Ее основу составляют регулярная физическая активность, сбалансированное питание и полноценный отдых для восстановления организма. Это профилактика заболеваний, управление стрессом и внимательное отношение к сигналам собственного тела. Инвестиции в эту сферу являются фундаментом для высокого качества жизни и реализации потенциала во всех остальных областях.", 7, 210f, R.drawable.ic_fitnes,iconWidthDp = 22, iconHeightDp = 32)
    )

    private val _allCourses = MutableLiveData<List<Course>>(
        listOf(
            Course(
                id = "1",
                title = "Материализация",
                description = "Углубленный курс по проработке внутренних блоков и достижению целей...",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                imageResId = R.drawable.sfera18,
                isApproved = true
            ),
            Course(
                id = "2",
                title = "Проверка",
                description = "...",
                sphereType = "ОТНОШЕНИЯ",
                imageResId = R.drawable.sfera18,
                isApproved = false
            ),
            Course(
                id = "3",
                title = "ЗДОРОВЬЕ",
                description = "Углубленный курс по проработке внутренних блоков и достижению целей...",
                sphereType = "ЗДОРОВЬЕ",
                imageResId = R.drawable.sfera18,
                isApproved = true
            ),
            Course(
                id = "4",
                title = "Материализация",
                description = "Углубленный курс по проработке внутренних блоков и достижению целей...",
                sphereType = "ЛИЧНОСТНЫЙ РОСТ",
                imageResId = R.drawable.sfera18,
                isApproved = true
            )
        )
    )

    // МЕТОДЫ СОХРАНЕНИЯ И ЗАГРУЗКИ (внизу, как ты привык)
    fun saveScore(categoryName: String, score: Int) {
        sectorsList.find { it.title.uppercase() == categoryName.uppercase() }?.score = score
        viewModelScope.launch(Dispatchers.IO) {
            wheelDao.insertScore(WheelScore(userId = 1, categoryName = categoryName, score = score, date = System.currentTimeMillis()))
        }
    }

    fun loadScoresFromDb(onFinished: () -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            // Вызываем новый метод из DAO
            val savedScores = wheelDao.getAllScoresForUser(1)

            savedScores.forEach { saved ->
                sectorsList.find { it.title.uppercase() == saved.categoryName.uppercase() }?.score = saved.score
            }
            launch(Dispatchers.Main) { onFinished() }
        }
    }

    fun getApprovedCoursesForSphere(sphereName: String): List<Course> {
        return _allCourses.value?.filter { it.sphereType.uppercase() == sphereName.uppercase() && it.isApproved } ?: emptyList()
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
}