package com.example.lifeharmonyapp.com.example.lifeharmonyapp


import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.R
import com.example.lifeharmonyapp.databinding.FragmentMyDayBinding

class MyDayFragment : Fragment() {

    private var _binding: FragmentMyDayBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMyDayBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateAffirmation(binding.item1.root, R.drawable.ic_brain, "Сегодня я позволяю себе дышать свободно и спокойно")
        updateAffirmation(binding.item2.root, R.drawable.ic_plane, "Я выбираю проживать этот день ярко и осознанно")
        updateAffirmation(binding.item3.root, R.drawable.ic_yogi, "Моя душа спокойна, и я слышу свою интуицию")
        updateAffirmation(binding.item4.root, R.drawable.ic_money, "Мои доходы растут с каждым днём")
        updateAffirmation(binding.item5.root, R.drawable.ic_heart, "Каждый день я выбираю заботиться о себе")
        updateAffirmation(binding.item6.root, R.drawable.ic_heart, "В моих отношениях царит взаимопонимание и доверие")

        binding.diaryCard1.setOnClickListener {
            onDiaryClicked("Дневник благодарностей")
        }

        binding.diaryCard2.setOnClickListener {
            onDiaryClicked("Дневник состояния")
        }

        binding.ivCardsFan.setOnClickListener {
            animateFanClick(binding.ivCardsFan)

            binding.ivCardsFan.postDelayed({
                findNavController().navigate(R.id.action_myDayFragment_to_makFragment)
            }, 700)
        }

        binding.btnDayMessage.setOnClickListener {
            findNavController().navigate(R.id.action_myDayFragment_to_dailyMessageFragment)
        }
    }

    private fun updateAffirmation(view: View, iconRes: Int, text: String) {
        val icon = view.findViewById<ImageView>(R.id.ivIcon)
        val textView = view.findViewById<TextView>(R.id.tvAffirmationText)

        icon.setImageResource(iconRes)
        textView.text = text
    }
    private fun onDiaryClicked(diaryName: String) {
        Toast.makeText(context, "Открываю: $diaryName", Toast.LENGTH_SHORT).show()
    }

    private fun animateFanClick(fanView: View) {
        //fanView.elevation = 60f

        val moveUp = ObjectAnimator.ofFloat(fanView, "translationY", -100f)
        val scaleUpX = ObjectAnimator.ofFloat(fanView, "scaleX", 1.1f)
        val scaleUpY = ObjectAnimator.ofFloat(fanView, "scaleY", 1.1f)

        val animatorSet = AnimatorSet()
        animatorSet.playTogether(moveUp, scaleUpX, scaleUpY)
        animatorSet.duration = 400
        animatorSet.start()
    }


    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}