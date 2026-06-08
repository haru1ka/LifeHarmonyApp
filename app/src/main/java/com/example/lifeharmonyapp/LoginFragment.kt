// ЭКРАН АВТОРИЗАЦИИ: проверяет email и пароль через Room, сохраняет ID активного пользователя в SharedPreferences для сессии и перенаправляет на Home или верификацию

package com.example.lifeharmonyapp

import android.content.Context // Добавили импорт
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.lifeharmonyapp.data.AppDatabase
import com.example.lifeharmonyapp.data.User
import com.example.lifeharmonyapp.databinding.FragmentLoginBinding
import kotlinx.coroutines.launch

class LoginFragment : Fragment(R.layout.fragment_login) {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentLoginBinding.bind(view)

        binding.button.setOnClickListener {
            loginUser()
        }

        binding.tvGoToRegistration.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registrationFragment)
        }

        binding.tvGoToReset.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_passwordRecoveryFragment)
        }
    }

    private fun loginUser() {
        val email = binding.etEmail.text.toString().trim()
        val password = binding.etPassword.text.toString()

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(requireContext(), "Заполните все поля", Toast.LENGTH_SHORT).show()
            return
        }

        viewLifecycleOwner.lifecycleScope.launch {
            val db = AppDatabase.getDatabase(requireContext())
            val user = db.userDao().getUserByEmail(email)

            if (user != null) {
                if (user.password == password) {

                    // --- КРИТИЧЕСКОЕ ИСПРАВЛЕНИЕ: СОХРАНЯЕМ СЕССИЮ ---
                    // Как только пароль подошел, мы запоминаем ID этого юзера
                    val sharedPref = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
                    sharedPref.edit().putInt("current_user_id", user.id).apply()
                    // -----------------------------------------------

                    if (user.isVerified == 1) {
                        Toast.makeText(requireContext(), "Приятного пользования!", Toast.LENGTH_SHORT).show()
                        findNavController().navigate(R.id.action_loginFragment_to_homeFragment)
                    } else {
                        Toast.makeText(requireContext(), "Подтвердите почту!", Toast.LENGTH_LONG).show()
                        val bundle = Bundle().apply { putString("user_email", email) }
                        findNavController().navigate(R.id.action_loginFragment_to_verificationFragment, bundle)
                    }
                } else {
                    Toast.makeText(requireContext(), "Неверный пароль", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}