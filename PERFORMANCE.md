# Аудит производительности

Проект не компилировался и не запускался при подготовке этих правок; замеров «до/после» нет.

## Исправлено
| Причина | Где | Что сделано |
|---|---|---|
| Release собирался без R8 | app/build.gradle.kts | Включён isMinifyEnabled, добавлены keep-правила для Shizuku/UserService |
| Запрос к PackageManager в композиции заголовка | MainActivity.appVersion | by lazy |
| Отметка приложения перезапускала всё содержимое экрана | MainActivity.Screen | Выбор читают только SelectionCount, ActionButton и строки |
| Новые списки вкладок при каждой перерисовке Screen | Screen: titles, icons | remember |
| Чтение кэша и новый ImageBitmap при рекомпозиции строки | AppIcon | remember(pkg) |
| Кэш 20 MiB вмещает около 250 иконок | appIconCache | 1/8 heap, 20–40 MiB |
| Загрузка текстуры при первом показе | loadCachedAppIcon | prepareToDraw() |
| Нет профиля для кода приложения | src/main/baseline-prof.txt | Добавлен (эффект не измерен) |

## Уже было в порядке
key и contentType в LazyColumn, изоляция выбора в строке, нормализованные строки поиска,
загрузка списка и иконок вне Main Thread, ограничение в 3 параллельные загрузки.
Фильтрация нескольких сотен готовых строк дешёвая, поэтому оставлена в композиции.

## Не менялось
При пересоздании Activity (например, повороте) список загружается заново и вкладка сбрасывается.
Исправление меняет хранение состояния экрана и требует отдельной проверки.

## Проверка на телефоне
1. Собрать release в GitHub Actions и установить поверх старой версии.
2. Проверить Shizuku: подключение, удаление и восстановление одного ненужного системного приложения.
3. Прокрутка, переключение вкладок, выбор, поиск, описание приложения, смена языка.
4. Замер: `adb shell dumpsys gfxinfo io.github.kibgamer03.deltrash reset`, выполнить прокрутку,
   затем `adb shell dumpsys gfxinfo io.github.kibgamer03.deltrash` (смотреть Janky frames и 90/95th percentile).
   Сравнивать release со старым release, не с debug.

## Откат R8
Если сборка или Shizuku сломаются: isMinifyEnabled = false в app/build.gradle.kts.
