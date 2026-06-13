package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentMakHintBinding

class MakHintFragment : Fragment(R.layout.fragment_mak_hint) {

    private var _binding: FragmentMakHintBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMakHintBinding.bind(view)

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        binding.tvHintText.text = "Эта карта говорит о периоде изменений. В твоей жизни начинается или уже происходит переход из одного состояния в другое. Старые модели поведения, убеждения или обстоятельства постепенно теряют силу, а новое направление только начинает проявляться.\n" +
                "\n" +
                "Возможно, ты ощущаешь внутреннее движение: желание перемен, поиск нового пути, потребность выйти за пределы привычного. Иногда такие моменты сопровождаются неопределённостью или вопросами о том, куда двигаться дальше. Это естественная часть процесса трансформации.\n" +
                "Посмотри на карту и попробуй почувствовать:\n" +
                "Что именно в твоей жизни сейчас меняется? Какая ситуация требует обновления, пересмотра или перехода на новый уровень?\n" +
                "\n" +
                "Обрати внимание, что из прошлого ты продолжаешь удерживать. Возможно, какие-то убеждения, роли, решения или отношения уже выполнили свою задачу и готовы завершиться. Освобождая место, ты позволяешь появиться новому. Эта карта предлагает не сопротивляться изменениям, а мягко войти в поток трансформации. Иногда достаточно сделать один небольшой шаг: признать, что этап завершён, и позволить себе двигаться дальше.\n"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}