package com.example.deltrash

/** Реклама и лишние приложения разных производителей. Все пакеты в UAD DB имеют уровень Recommended. */
data class Bloat(val pkg: String, val ru: String, val en: String, val uz: String)

val extraBloat = listOf(
    Bloat("com.mi.globalbrowser", "Браузер Xiaomi с рекламой и слежкой", "Xiaomi browser with ads and trackers", "Reklama va kuzatuvli Xiaomi brauzeri"),
    Bloat("com.miui.android.fashiongallery", "Карусель обоев на экране блокировки", "Lock screen wallpaper carousel", "Qulf ekranidagi fon rasmlari karuseli"),
    Bloat("com.xiaomi.glgm", "Игры Xiaomi", "Xiaomi Games", "Xiaomi o‘yinlari"),
    Bloat("com.mipay.wallet.in", "Платежи Mi Pay", "Mi Pay payments", "Mi Pay to‘lovlari"),
    Bloat("com.miui.daemon", "Фоновый сбор данных MIUI", "MIUI background data collection", "MIUI fonda ma’lumot yig‘ishi"),
    Bloat("com.samsung.android.app.spage", "Лента Samsung Free / Bixby Home", "Samsung Free news feed", "Samsung Free yangiliklar lentasi"),
    Bloat("com.samsung.android.game.gamehome", "Игровой центр Samsung", "Samsung Game Launcher", "Samsung o‘yin markazi"),
    Bloat("com.samsung.android.bixby.agent", "Голосовой помощник Bixby", "Bixby assistant", "Bixby yordamchisi"),
    Bloat("com.samsung.android.bixby.wakeup", "Голосовая активация Bixby", "Bixby voice wake-up", "Bixby’ni ovoz bilan yoqish"),
    Bloat("com.samsung.android.visionintelligence", "Распознавание камерой Bixby Vision", "Bixby Vision camera recognition", "Bixby Vision kamera orqali aniqlash"),
    Bloat("com.samsung.android.arzone", "AR-функции камеры Samsung", "Samsung camera AR features", "Samsung kamerasi AR funksiyalari"),
    Bloat("com.samsung.android.aremoji", "AR Emoji", "AR Emoji", "AR Emoji"),
    Bloat("com.samsung.android.app.tips", "Советы Samsung", "Samsung tips", "Samsung maslahatlari"),
    Bloat("com.samsung.android.kidsinstaller", "Установщик детского режима", "Kids mode installer", "Bolalar rejimi o‘rnatuvchisi"),
    Bloat("com.aura.oobe.samsung", "AppCloud: навязывает установку приложений", "AppCloud: pushes app installs", "AppCloud: ilova o‘rnatishni tiqishtiradi"),
    Bloat("com.aura.oobe.samsung.gl", "AppCloud: навязывает установку приложений", "AppCloud: pushes app installs", "AppCloud: ilova o‘rnatishni tiqishtiradi"),
    Bloat("com.ironsource.appcloud.oobe", "AppCloud: навязывает установку приложений", "AppCloud: pushes app installs", "AppCloud: ilova o‘rnatishni tiqishtiradi"),
    Bloat("com.dti.samsung", "Digital Turbine: ставит рекламные приложения", "Digital Turbine: installs promoted apps", "Digital Turbine: reklama ilovalarini o‘rnatadi"),
    Bloat("com.heytap.browser", "Браузер HeyTap с рекламой", "HeyTap browser with ads", "Reklamali HeyTap brauzeri"),
    Bloat("com.heytap.pictorial", "Журнал на экране блокировки", "Lock screen magazine", "Qulf ekrani jurnali"),
    Bloat("com.opos.cs", "Папки с рекламными приложениями", "Folders with sponsored apps", "Reklama ilovalari papkalari"),
    Bloat("com.nearme.gamecenter", "Игровой центр OPPO/realme", "OPPO/realme Game Center", "OPPO/realme o‘yin markazi"),
    Bloat("com.vivo.browser", "Браузер vivo со слежкой", "vivo browser with trackers", "Kuzatuvli vivo brauzeri"),
    Bloat("com.vivo.globalsearch", "Глобальный поиск vivo", "vivo global search", "vivo global qidiruvi"),
    Bloat("com.huawei.gamebox", "Игровой центр Huawei", "Huawei game center", "Huawei o‘yin markazi"),
    Bloat("com.huawei.browser", "Браузер Huawei", "Huawei browser", "Huawei brauzeri"),
    Bloat("com.huawei.tips", "Подсказки и уведомления Huawei", "Huawei feature tips", "Huawei maslahatlari"),
    Bloat("com.huawei.hiskytone", "Платный интернет в роуминге SkyTone", "SkyTone paid roaming data", "SkyTone pullik rouming interneti"),
    Bloat("com.transsion.phoenix", "Браузер Phoenix (Tecno, Infinix, itel)", "Phoenix browser (Tecno, Infinix, itel)", "Phoenix brauzeri (Tecno, Infinix, itel)"),
    Bloat("com.transsnet.store", "Магазин Palm Store с рекламой и слежкой", "Palm Store with ads and trackers", "Reklama va kuzatuvli Palm Store"),
    Bloat("com.talpa.hibrowser", "Браузер Hi Browser", "Hi Browser", "Hi Browser brauzeri"),
    Bloat("com.transsion.magicshow", "Видеоплеер с рекламой", "Video player with ads", "Reklamali video pleyer"),
    Bloat("com.motorola.genie", "Справка Moto Help", "Moto Help", "Moto Help yordami"),
    Bloat("com.facebook.katana", "Facebook. Удалите, если не пользуетесь.", "Facebook. Remove if unused.", "Facebook. Ishlatmasangiz o‘chiring."),
    Bloat("com.linkedin.android", "LinkedIn. Удалите, если не пользуетесь.", "LinkedIn. Remove if unused.", "LinkedIn. Ishlatmasangiz o‘chiring."),
    Bloat("com.booking", "Booking.com. Удалите, если не пользуетесь.", "Booking.com. Remove if unused.", "Booking.com. Ishlatmasangiz o‘chiring."),
    Bloat("com.netflix.partner.activation", "Предустановленная активация Netflix", "Preinstalled Netflix activation", "Oldindan o‘rnatilgan Netflix faollashtirish")
)
