package com.example.ui

sealed class Language(val code: String, val label: String) {
    object Kazakh : Language("kk", "Қазақша")
    object Russian : Language("ru", "Русский")
}

object LocaleManager {
    fun getString(key: String, language: Language): String {
        val strings = when (language) {
            Language.Kazakh -> mapOf(
                "app_title" to "Qazaq Taxi",
                "tagline" to "Жолдар бізді біріктіреді",
                "passenger_entrance" to "Жолаушы ретінде кіру",
                "driver_entrance" to "Жүргізуші ретінде тіркелу",
                
                // Registration / Auth general
                "full_name" to "Аты-жөні",
                "phone_number" to "Телефон нөмірі",
                "email" to "Электрондық пошта",
                "password" to "Құпия сөз",
                "confirm_password" to "Құпия сөзді растау",
                "register_button" to "Тіркелу",
                "login_button" to "Кіру",
                "no_account" to "Тіркелген жоқсыз ба? Тіркелу",
                "have_account" to "Тіркелген аккаунт бар ма? Кіру",
                "error_passwords_dont_match" to "Құпия сөздер сәйкес келмейді!",
                "error_fields_empty" to "Барлық өрістерді толтырыңыз!",
                "error_wrong_login" to "Телефон нөмірі немесе құпия сөз қате!",
                "registration_success" to "Тіркелу сәтті аяқталды!",
                
                // Passenger map panel
                "select_pickup" to "Қай жерден алу керек? (Алу мекенжайы)",
                "select_dropoff" to "Қай жерге бару керек? (Баратын мекенжай)",
                "pickup_placeholder" to "Мысалы: Абай даңғылы, 15",
                "dropoff_placeholder" to "Мысалы: Республика даңғылы, 48",
                "estimated_price" to "Жол ақысының болжамды бағасы",
                "distance" to "Қашықтық",
                "call_taxi" to "Такси шақыру",
                "searching_driver" to "Жүргізуші ізделінуде...",
                "driver_accepted" to "Тапсырыс қабылданды!",
                "driver_arrived" to "Жүргізуші келді! Төменге түсіңіз.",
                "trip_started" to "Сапар басталды. Ақ жол!",
                "trip_completed" to "Сапар аяқталды. Төлем жасалды!",
                "driver_info" to "Жүргізуші және Көлік",
                "cancel_ride" to "Сапардан бас тарту",
                "history" to "Сапарлар тарихы",
                "profile" to "Профиль",
                "logout" to "Шығу",
                "history_empty" to "Сапарлар тарихы бос",
                "add_review" to "Сапарды бағалау",
                "submit_review" to "Бағаны жіберу",
                "review_placeholder" to "Жүргізуші мен сапар туралы пікіріңіз...",
                "rating_title" to "Бізге баға беріңіз",
                
                // Driver registration documents
                "personal_info" to "1. Жеке ақпарат",
                "documents_info" to "2. Құжаттар жүктеу",
                "vehicle_info" to "3. Көлік ақпараты",
                
                "upload_id_front" to "Жеке куәліктің алдыңғы жағының фотосы",
                "upload_id_back" to "Жеке куәліктің артқы жағының фотосы",
                "upload_driver_license" to "Жүргізуші куәлігінің фотосы",
                "upload_selfie" to "Өзінің селфи фотосы",
                "upload_car_photo" to "Көліктің фотосы",
                "photo_selected" to "Фото таңдалды (Симуляция)",
                "photo_pending" to "Фото таңдалмады",
                
                "car_brand" to "Көлік маркасы (мысалы: Toyota)",
                "car_model" to "Көлік моделі (мысалы: Camry)",
                "car_plate" to "Мемлекеттік нөмірі (мысалы: 777AAA01)",
                "car_color" to "Көлік түсі (мысалы: Ақ)",
                
                "driver_pending_title" to "Өтініш жіберілді",
                "driver_pending_msg" to "Сіздің өтінішіңіз әкімші тексеруіне жіберілді. Әкімші мақұлдамайынша жүргізуші жүйеге кіре алмайды.",
                "driver_rejected_title" to "Өтініш қабылданбады",
                "driver_rejected_msg" to "Сіздің құжаттарыңыз тексеруден өтпеді. Қайта тіркелуді өтінеміз.",
                
                // Driver Work Screen
                "driver_panel" to "Жүргізуші режимі",
                "online" to "ТЕК КЕЗЕКТЕ (ОНЛАЙН)",
                "offline" to "КЕЗЕКТЕН ШЫҚУ (ОФФЛАЙН)",
                "incoming_orders" to "Жаңа тапсырыстар",
                "no_orders" to "Қазіргі уақытта жаңа тапсырыстар жоқ...",
                "accept_order" to "Тапсырысты қабылдау",
                "dist_to_passenger" to "Жолаушыға дейінгі қашықтық",
                "start_trip" to "Сапарды бастау",
                "complete_trip" to "Сапарды аяқтау",
                "daily_earnings" to "Күндік табыс",
                "today_total" to "Бүгінгі жалпы табыс",
                "currency" to "₸",
                "km" to "км",
                
                // Admin Simulator Helper
                "admin_bar" to "Тексеру үшін Әкімші панели (Симулятор)",
                "admin_desc" to "Осы панель арқылы тіркелген жүргізушілерді мақұлдап (approve) немесе қабылдамай (reject) тексеруге болады:",
                "approve" to "Мақұлдау (Approve)",
                "reject" to "Бас тарту (Reject)",
                "admin_no_drivers" to "Әлі жүргізушілер тіркелмеген"
            )
            Language.Russian -> mapOf(
                "app_title" to "Qazaq Taxi",
                "tagline" to "Дороги объединяют нас",
                "passenger_entrance" to "Войти как пассажир",
                "driver_entrance" to "Зарегистрироваться как водитель",
                
                // Registration / Auth general
                "full_name" to "ФИО",
                "phone_number" to "Номер телефона",
                "email" to "Электронная почта",
                "password" to "Пароль",
                "confirm_password" to "Подтверждение пароля",
                "register_button" to "Зарегистрироваться",
                "login_button" to "Войти",
                "no_account" to "Нет аккаунта? Зарегистрироваться",
                "have_account" to "Есть аккаунт? Войти",
                "error_passwords_dont_match" to "Пароли не совпадают!",
                "error_fields_empty" to "Пожалуйста, заполните все поля!",
                "error_wrong_login" to "Неверный номер телефона или пароль!",
                "registration_success" to "Регистрация прошла успешно!",
                
                // Passenger map panel
                "select_pickup" to "Откуда вас забрать? (Точка отправления)",
                "select_dropoff" to "Куда едем? (Точка назначения)",
                "pickup_placeholder" to "Например: проспект Абая, 15",
                "dropoff_placeholder" to "Например: проспект Республики, 48",
                "estimated_price" to "Примерная стоимость поездки",
                "distance" to "Расстояние",
                "call_taxi" to "Вызвать такси",
                "searching_driver" to "Поиск водителя...",
                "driver_accepted" to "Заказ принят водителем!",
                "driver_arrived" to "Водитель ожидает вас! Пожалуйста, выходите.",
                "trip_started" to "Поездка началась. Счастливого пути!",
                "trip_completed" to "Поездка завершена. Оплата произведена!",
                "driver_info" to "Информация о водителе",
                "cancel_ride" to "Отменить поездку",
                "history" to "История поездок",
                "profile" to "Профиль",
                "logout" to "Выйти",
                "history_empty" to "История поездок пуста",
                "add_review" to "Оценить поездку",
                "submit_review" to "Отправить отзыв",
                "review_placeholder" to "Напишите ваш отзыв о водителе...",
                "rating_title" to "Оцените нашу работу",
                
                // Driver registration documents
                "personal_info" to "1. Личная информация",
                "documents_info" to "2. Загрузка документов",
                "vehicle_info" to "3. Информация о транспорте",
                
                "upload_id_front" to "Фото удостоверения личности (лицевая сторона)",
                "upload_id_back" to "Фото удостоверения личности (обратная сторона)",
                "upload_driver_license" to "Фото водительского удостоверения",
                "upload_selfie" to "Фотография селфи",
                "upload_car_photo" to "Фотография автомобиля",
                "photo_selected" to "Фото выбрано (Симуляция)",
                "photo_pending" to "Фото не выбрано",
                
                "car_brand" to "Марка авто (например: Toyota)",
                "car_model" to "Модель авто (например: Camry)",
                "car_plate" to "Гос. номер (например: 777AAA01)",
                "car_color" to "Цвет авто (например: Белый)",
                
                "driver_pending_title" to "Заявка отправлена",
                "driver_pending_msg" to "Ваша заявка отправлена на проверку администратором. Водитель не сможет войти в систему до одобрения администрацией.",
                "driver_rejected_title" to "Заявка отклонена",
                "driver_rejected_msg" to "Ваши документы не прошли проверку. Пожалуйста, зарегистрируйтесь повторно.",
                
                // Driver Work Screen
                "driver_panel" to "Режим Водителя",
                "online" to "НА ЛИНИИ (ОНЛАЙН)",
                "offline" to "СОЙТИ С ЛИНИИ (ОФФЛАЙН)",
                "incoming_orders" to "Новые заказы",
                "no_orders" to "На данный момент новых заказов нет...",
                "accept_order" to "Принять заказ",
                "dist_to_passenger" to "Расстояние до пассажира",
                "start_trip" to "Начать поездку",
                "complete_trip" to "Завершить поездку",
                "daily_earnings" to "Дневной заработок",
                "today_total" to "Общий заработок за сегодня",
                "currency" to "₸",
                "km" to "км",
                
                // Admin Simulator Helper
                "admin_bar" to "Панель Администратора для тестов (Симулятор)",
                "admin_desc" to "Через эту панель можно моментально одобрять (approve) или отклонять (reject) водителей в базе:",
                "approve" to "Одобрить (Approve)",
                "reject" to "Отклонить (Reject)",
                "admin_no_drivers" to "Водители еще не зарегистрированы"
            )
        }
        return strings[key] ?: key
    }
}
