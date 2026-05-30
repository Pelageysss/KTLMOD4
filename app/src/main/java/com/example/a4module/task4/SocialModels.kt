package com.example.a4module.task4

import kotlinx.serialization.Serializable

/**
 * Модель поста в социальной ленте
 */
@Serializable
data class SocialPost(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String,
    val avatarUrl: String
)

/**
 * Модель комментария
 */
@Serializable
data class Comment(
    val postId: Int,
    val id: Int,
    val name: String,
    val body: String
)

/**
 * Состояние загрузки поста
 */
sealed class LoadingState {
    object Loading : LoadingState()
    object Ready : LoadingState()
    data class Error(val message: String) : LoadingState()
}

/**
 * Полные данные поста с аватаркой и комментариями
 */
data class PostWithDetails(
    val post: SocialPost,
    val avatarState: LoadingState = LoadingState.Loading,
    val avatarColor: String = "#CCCCCC",
    val comments: List<Comment> = emptyList(),
    val commentsState: LoadingState = LoadingState.Loading
)

/**
 * Локальные данные постов (имитация social_posts.json)
 */
val samplePosts = listOf(
    SocialPost(1, 1, "Красивый закат сегодня", "Смотрите, какой цвет неба! Просто невероятно красиво.", "https://i.pravatar.cc/150?img=1"),
    SocialPost(2, 2, "Новый кофе-мастер-класс", "Приходите все! Будем учиться готовить латте-арт.", "https://i.pravatar.cc/150?img=2"),
    SocialPost(3, 3, "Моя новая книга", "Наконец-то дочитал 'Война и мир'. Рекомендую всем!", "https://i.pravatar.cc/150?img=3"),
    SocialPost(4, 4, "Утренняя пробежка", "5 км за 25 минут - новый личный рекорд!", "https://i.pravatar.cc/150?img=4"),
    SocialPost(5, 5, "Рецепт дня", "Сегодня готовлю пасту карбонара. Секрет в свежих яйцах!", "https://i.pravatar.cc/150?img=5"),
    SocialPost(6, 6, "Путешествие в горы", "Невероятные виды с вершины! Стоило подняться.", "https://i.pravatar.cc/150?img=6"),
    SocialPost(7, 7, "Новый проект на работе", "Начинаем разработку мобильного приложения на Kotlin.", "https://i.pravatar.cc/150?img=7"),
    SocialPost(8, 8, "Домашний питомец", "Познакомьтесь с моим котом Барсиком!", "https://i.pravatar.cc/150?img=8"),
    SocialPost(9, 9, "Концерт вчера", "Отличное выступление! Атмосфера была потрясающей.", "https://i.pravatar.cc/150?img=9"),
    SocialPost(10, 10, "Учусь играть на гитаре", "Первый аккорд взят! Впереди долгий путь.", "https://i.pravatar.cc/150?img=10"),
    SocialPost(11, 11, "Весенняя уборка", "Наконец-то навел порядок в квартире.", "https://i.pravatar.cc/150?img=11"),
    SocialPost(12, 12, "Новый фильм", "Посмотрел 'Дюну 2' - это шедевр!", "https://i.pravatar.cc/150?img=12")
)

/**
 * Локальные данные комментариев (имитация comments.json)
 */
val sampleComments = listOf(
    // Комментарии к посту 1
    Comment(1, 101, "Аня", "Очень красиво!"),
    Comment(1, 102, "Макс", "Где это снято?"),
    Comment(1, 103, "Лена", "Потрясающий вид!"),
    
    // Комментарии к посту 2
    Comment(2, 201, "Ольга", "Записываюсь!"),
    Comment(2, 202, "Дима", "Во сколько начало?"),
    
    // Комментарии к посту 3
    Comment(3, 301, "Катя", "Тоже хочу прочитать!"),
    Comment(3, 302, "Саша", "Классика!"),
    
    // Комментарии к посту 4
    Comment(4, 401, "Игорь", "Молодец! Так держать!"),
    Comment(4, 402, "Марина", "Вдохновляешь!"),
    Comment(4, 403, "Петя", "Какой маршрут?"),
    
    // Комментарии к посту 5
    Comment(5, 501, "Наташа", "Поделись рецептом!"),
    
    // Комментарии к посту 6
    Comment(6, 601, "Вика", "Какая высота?"),
    Comment(6, 602, "Андрей", "Хочу туда!"),
    Comment(6, 603, "Юля", "Красота!"),
    Comment(6, 604, "Костя", "Сколько шли?"),
    
    // Комментарии к посту 7
    Comment(7, 701, "Сергей", "Удачи в проекте!"),
    Comment(7, 702, "Алина", "Kotlin - отличный выбор!"),
    
    // Комментарии к посту 8
    Comment(8, 801, "Даша", "Какой милый!"),
    Comment(8, 802, "Рома", "Сколько ему лет?"),
    
    // Комментарии к посту 9
    Comment(9, 901, "Женя", "Кто выступал?"),
    
    // Комментарии к посту 10
    Comment(10, 1001, "Таня", "Молодец! Продолжай!"),
    Comment(10, 1002, "Миша", "Какую гитару купил?"),
    
    // Комментарии к посту 11
    Comment(11, 1101, "Оля", "Вдохновляешь на уборку!"),
    
    // Комментарии к посту 12
    Comment(12, 1201, "Паша", "Согласен, фильм топ!"),
    Comment(12, 1202, "Света", "Хочу посмотреть!"),
    Comment(12, 1203, "Артём", "Книга лучше!")
)
