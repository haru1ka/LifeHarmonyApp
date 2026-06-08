// ПЕРЕЧИСЛЕНИЕ СФЕР ЖИЗНИ: централизованный список констант для всех категорий приложения, исключающий опечатки при фильтрации и логике

package com.example.lifeharmonyapp.com.example.lifeharmonyapp

enum class LifeSphere(val title: String) {
    PERSONAL_GROWTH("ЛИЧНОСТНЫЙ РОСТ"),
    RELATIONSHIPS("ОТНОШЕНИЯ"),
    HEALTH("ЗДОРОВЬЕ"),
    CAREER("КАРЬЕРА"),
    BRIGHTNESS_OF_LIFE("ЯРКОСТЬ ЖИЗНИ"),
    SPIRITUALITY("ДУХОВНОСТЬ")
}