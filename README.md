![ActionBar Maker](https://iili.io/CTWt3nn.md.png)

[CurseForge](https://www.curseforge.com/minecraft/mc-mods/abm-actionbar-maker) · [Modrinth](https://modrinth.com/mod/abm-actionbar-maker)

# Actionbar Maker 1.4.0

A Forge mod for Minecraft 1.20.1 that lets operators create, edit, save and play custom actionbars through an in-game GUI or commands.

- **Minecraft:** 1.20.1
- **Forge:** 47.x
- **Java:** 17
- **Mod ID:** `actionbar_maker`

## Features

- GUI manager and actionbar editor.
- Save actionbars per world as JSON files.
- Text fragments with individual colors and formatting: bold, italic, underline, strikethrough and obfuscated.
- Minecraft `&` formatting-code input.
- Fade-in, stay and fade-out timing.
- Optional PNG head/icon beside the text.
- Text vertical offset (`offsetY`).
- Reusable actionbar templates.
- Actionbar groups/sequences with per-entry pauses and timings.
- Playback and stop commands.
- Client-side actionbar history (last 20 displayed messages; cleared when the client session ends).
- Client-only background themes: Standard, Minimalist and RPG.
- Client-side background controls: opacity, background/border/glow colors, border thickness, corner radius, padding, patterns, glow and shadow.
- HSV cursor-based color picker.
- Appearance settings are local to each client. They do not change actionbar text or get synchronized from the server.

## Permissions

The `/abm` command requires permission level 2 (operator). Saving or deleting actionbars, groups and templates through client-to-server packets is also restricted to permission level 2.

## Commands

### Open the manager and editor

```mcfunction
/abm
/abm create "Actionbar name"
```

`/abm` opens the manager. `/abm create` opens the editor for the specified actionbar; if it does not exist yet, a new one is created.

### Play an actionbar or a group

```mcfunction
/abm play "Actionbar name" @a
/abm play "Actionbar name" @a <fadeIn> <stay> <fadeOut>
```

Example:

```mcfunction
/abm play "Welcome" @a 5 40 10
```

Timing values are in ticks (20 ticks = 1 second). For a single actionbar, omitted timing values use the values saved in that actionbar.

The same command plays a saved group:

```mcfunction
/abm play "Intro sequence" @a
```

For a group, each entry uses its own `Pause Before`, `Fade In`, `Stay`, `Fade Out` and `Pause After` values from the group editor. The optional single-actionbar timing arguments do not override group entry timings.

### Stop playback

```mcfunction
/abm stop
/abm stop @a
```

Without a target selector, playback is stopped for the command-executing player. With a selector, playback is stopped for the selected players.

### Delete an actionbar or group

```mcfunction
/abm delete "Actionbar name"
/abm delete "Intro sequence"
```

The command checks saved actionbars first and then groups.

### Create and immediately play an actionbar

```mcfunction
/abm make <targets> "<text>"
/abm make <targets> "<text>" <fadeIn> <stay> <fadeOut>
/abm make <targets> "<text>" <fadeIn> <stay> <fadeOut> <head> <offsetY>
```

Example:

```mcfunction
/abm make @a "&6Welcome, &f%player%!" 5 40 10
```

`fadeIn`, `stay` and `fadeOut` are optional when supplied in order. `head` is the PNG name from the heads folder (without the `.png` extension). `offsetY` accepts values from `-8` to `8`; negative values move the text upward and positive values move it downward.

Text supports the mod's `&` formatting codes. Available placeholders depend on the actionbar formatter; for example `%player%` inserts the target player's name.

## File locations

### Per-world data

Files are stored in the active world's root folder:

- Actionbars: `<world>/abm/actionbars/*.json`
- Groups: `<world>/abm/sequences/*.json`

### Global configuration

- Templates: `config/abm/templates/*.json`
- PNG heads: `config/abm/heads/*.png`
- Client-only appearance settings: `config/abm/style.json`

The appearance file is local to each client. Each player can use their own theme and background settings while seeing the same server-sent actionbar text.

## Using the GUI

1. Run `/abm` to open the manager.
2. Use **Create** to make an actionbar, or select an existing one to edit it.
3. Save the actionbar. It is stored in the current world's `abm/actionbars` folder.
4. To make a group, open an actionbar in the editor and use the group creation option. Add entries, arrange their order and set each entry's timing.
5. Switch the manager to the **Groups** view to browse and manage saved groups.
6. Open **Appearance** in the manager to configure the local background style.

## Appearance settings

The Appearance screen changes only the actionbar background and its decorations. It does not alter text, text colors, text formatting, placeholders, or head images.

Available themes:

- **Standard** — the classic background.
- **Minimalist** — a restrained background and border.
- **RPG** — a decorative fantasy-style frame.

Additional controls include background opacity and color, border enable/color/thickness, corner radius, horizontal and vertical padding, background pattern, glow enable/color/intensity and shadow enable/intensity. The color picker supports selecting hue, saturation and brightness with the mouse.

## Notes

- Timing values are measured in game ticks.
- Actionbar and group files belong to the world in which they were created. Copy the corresponding JSON files if you want to move them to another world.
- Templates and PNG heads are shared through the instance's `config/abm` folder.
- Client appearance settings are not sent to the server.
- The actionbar overlay is rendered by the client above normal GUI elements. While ABM is displaying a message, it clears the vanilla title actionbar so the two displays do not compete.

---

# Русский — Actionbar Maker 1.4.0

Мод для Forge 1.20.1, позволяющий создавать, редактировать, сохранять и воспроизводить собственные экшнбары через игровой интерфейс и команды.

- **Minecraft:** 1.20.1
- **Forge:** 47.x
- **Java:** 17
- **Mod ID:** `actionbar_maker`

## Возможности

- GUI-менеджер и редактор экшнбаров.
- Сохранение экшнбаров в JSON-файлах текущего мира.
- Фрагменты текста с индивидуальными цветами и форматированием: жирный, курсив, подчёркивание, зачёркивание и скрытый текст.
- Ввод форматирования Minecraft через коды `&`.
- Настройка времени появления, показа и исчезновения.
- Необязательная PNG-голова/иконка рядом с текстом.
- Вертикальное смещение текста (`offsetY`).
- Шаблоны экшнбаров.
- Группы экшнбаров с индивидуальными паузами и временем для каждого элемента.
- Команды воспроизведения и остановки.
- Клиентская история последних 20 выведенных сообщений (очищается после завершения клиентской сессии).
- Клиентские темы фона: стандартная, минималистичная и RPG.
- Настройки фона: прозрачность, цвета фона/рамки/свечения, толщина рамки, скругление, отступы, узоры, свечение и тень.
- Выбор цвета мышью через HSV-палитру.
- Настройки оформления хранятся на клиенте. Они не изменяют текст экшнбара и не синхронизируются с сервера.

## Права доступа

Команды `/abm` требуют уровень разрешений 2 (оператор). Сохранение и удаление экшнбаров, групп и шаблонов через сетевые пакеты также доступно только игрокам с уровнем разрешений 2.

## Команды

### Открыть менеджер и редактор

```mcfunction
/abm
/abm create "Название экшнбара"
```

`/abm` открывает менеджер. `/abm create` открывает редактор указанного экшнбара; если такого экшнбара ещё нет, создаётся новый.

### Воспроизвести экшнбар или группу

```mcfunction
/abm play "Название экшнбара" @a
/abm play "Название экшнбара" @a <fadeIn> <stay> <fadeOut>
```

Пример:

```mcfunction
/abm play "Welcome" @a 5 40 10
```

Время указывается в тиках (20 тиков = 1 секунда). Если значения времени для одиночного экшнбара не указаны, используются сохранённые в нём значения.

Эта же команда воспроизводит сохранённую группу:

```mcfunction
/abm play "Вступление" @a
```

Для группы используются индивидуальные параметры каждого элемента из редактора: `До`, `Вход`, `Показ`, `Выход` и `После`. Дополнительные аргументы времени для одиночного экшнбара не переопределяют параметры элементов группы.

### Остановить воспроизведение

```mcfunction
/abm stop
/abm stop @a
```

Без селектора команда останавливает воспроизведение у игрока, выполнившего команду. С селектором — у выбранных игроков.

### Удалить экшнбар или группу

```mcfunction
/abm delete "Название экшнбара"
/abm delete "Название группы"
```

Сначала команда ищет одиночный экшнбар, затем группу.

### Создать и сразу воспроизвести экшнбар

```mcfunction
/abm make <targets> "<текст>"
/abm make <targets> "<текст>" <fadeIn> <stay> <fadeOut>
/abm make <targets> "<текст>" <fadeIn> <stay> <fadeOut> <head> <offsetY>
```

Пример:

```mcfunction
/abm make @a "&6Добро пожаловать, &f%player%!" 5 40 10
```

`fadeIn`, `stay` и `fadeOut` можно не указывать, если они идут последовательно. `head` — имя PNG-файла из папки голов без расширения `.png`. `offsetY` принимает значения от `-8` до `8`: отрицательные смещают текст вверх, положительные — вниз.

В тексте поддерживаются коды форматирования `&`. Доступные плейсхолдеры зависят от форматтера экшнбаров; например, `%player%` подставляет имя целевого игрока.

## Где хранятся файлы

### Данные конкретного мира

Файлы находятся в корневой папке активного мира:

- Экшнбары: `<папка мира>/abm/actionbars/*.json`
- Группы: `<папка мира>/abm/sequences/*.json`

### Общая конфигурация

- Шаблоны: `config/abm/templates/*.json`
- PNG-головы: `config/abm/heads/*.png`
- Клиентские настройки оформления: `config/abm/style.json`

Файл оформления локален для каждого клиента. Игроки могут использовать разные темы и настройки фона, при этом текст экшнбара, получаемый от сервера, остаётся одинаковым.

## Работа с GUI

1. Выполни `/abm`, чтобы открыть менеджер.
2. Используй **Создать**, чтобы добавить экшнбар, или выбери существующий для редактирования.
3. Сохрани экшнбар. Он появится в папке `abm/actionbars` текущего мира.
4. Чтобы создать группу, открой экшнбар в редакторе и используй создание группы. Добавляй элементы, меняй их порядок и настраивай время каждого.
5. Переключись на вкладку **Группы** в менеджере, чтобы просматривать и управлять сохранёнными группами.
6. Открой **Оформление** в менеджере, чтобы настроить локальный вид фона.

## Настройки оформления

Раздел «Оформление» изменяет только фон экшнбара и декоративные элементы. Текст, его цвета и форматирование, плейсхолдеры и изображения голов не изменяются.

Доступны темы:

- **Стандартная** — классический фон.
- **Минималистичная** — сдержанный фон и рамка.
- **RPG** — декоративная рамка в фэнтезийном стиле.

Дополнительно можно настроить прозрачность и цвет фона, включение/цвет/толщину рамки, скругление углов, горизонтальные и вертикальные отступы, узор, включение/цвет/интенсивность свечения и включение/интенсивность тени. Выбор цвета доступен через палитру оттенка, насыщенности и яркости.

## Примечания

- Все значения времени указываются в игровых тиках.
- Экшнбары и группы принадлежат миру, в котором были созданы. Чтобы перенести их в другой мир, скопируй соответствующие JSON-файлы.
- Шаблоны и PNG-головы доступны через общую папку экземпляра `config/abm`.
- Настройки оформления не передаются серверу.
- Клиентский overlay отображается поверх обычного GUI. Пока ABM показывает сообщение, он очищает ванильный actionbar из `/title`, чтобы два сообщения не перекрывали друг друга.
