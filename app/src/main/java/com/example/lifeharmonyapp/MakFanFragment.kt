package com.example.lifeharmonyapp.com.example.lifeharmonyapp

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.lifeharmonyapp.R
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.databinding.FragmentMakAnimationBinding

class MakFanFragment : Fragment(R.layout.fragment_mak_animation) {

    private var _binding: FragmentMakAnimationBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMakAnimationBinding.bind(view)

        val cards = listOf(binding.card1, binding.card2, binding.card3, binding.card4, binding.card5)

        cards.forEach { card ->
            card.setOnClickListener { _ ->
                // Блокируем дальнейшие клики
                cards.forEach { it.isEnabled = false }

                // 1. Запускаем анимацию "перекатывания" (собираем карты в центр)
                performShuffleAnimation(cards) {
                    // 2. Выбираем любую случайную карту из списка
                    val randomCard = cards.random()

                    // 3. Достаем случайную карту и переворачиваем
                    animateRandomCardToCenter(randomCard)
                }
            }
        }
    }

    private fun performShuffleAnimation(cards: List<View>, onComplete: () -> Unit) {
        val animSet = AnimatorSet()
        val animators = cards.map { card ->
            // Сбрасываем смещение и поворот, чтобы карты "сошлись" в стопку
            val moveX = ObjectAnimator.ofFloat(card, "translationX", 0f)
            val moveY = ObjectAnimator.ofFloat(card, "translationY", 0f)
            val rotate = ObjectAnimator.ofFloat(card, "rotation", 0f)
            AnimatorSet().apply { playTogether(moveX, moveY, rotate) }
        }

        animSet.playTogether(animators)
        animSet.duration = 600
        animSet.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                onComplete()
            }
        })
        animSet.start()
    }

    private fun animateRandomCardToCenter(card: View) {
        // Устанавливаем максимальный приоритет отрисовки, чтобы карта была сверху
        card.elevation = 100f

        card.animate()
            .translationY(-150f) // Смещаем в центр экрана (настройте под ваш UI)
            .scaleX(1.3f)
            .scaleY(1.3f)
            .setDuration(500)
            .withEndAction {
                performFlip(card)
            }
            .start()
    }

    private fun performFlip(view: View) {
        val flip = ObjectAnimator.ofFloat(view, "rotationY", 0f, 180f)
        flip.duration = 800

        flip.addUpdateListener { animator ->
            val angle = animator.animatedValue as Float
            if (angle > 90f) {
                view.findViewById<ImageView>(R.id.ivCardImage)?.setImageResource(R.drawable.img_card_face)
            }
        }

        // Добавляем переход после завершения переворота
        flip.addListener(object : AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: Animator) {
                // Небольшая задержка, чтобы пользователь успел увидеть результат
                view.postDelayed({
                    // Переход на экран деталей карты
                    // Убедитесь, что ID экшена совпадает с вашим nav_graph
                    findNavController().navigate(R.id.action_makFanFragment_to_makDetailFragment)
                }, 500)
            }
        })
        flip.start()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}