import java.util.*;
import java.util.concurrent.TimeUnit;

public class Main {
    private static final String ANSI_RESET = "\u001B[0m";
    private static final String ANSI_RED = "\u001B[31m";
    private static final String ANSI_GREEN = "\u001B[32m";
    private static final String ANSI_YELLOW = "\u001B[33m";
    private static final String ANSI_BLUE = "\u001B[34m";
    private static final String ANSI_PURPLE = "\u001B[35m";
    private static final String ANSI_CYAN = "\u001B[36m";

    private static Scanner sc = new Scanner(System.in);
    private static Random r = new Random();

    public static void main(String[] args) throws InterruptedException {
        showIntro();

        System.out.print("\nВведите ваше имя капитана: ");
        String captainName = sc.nextLine();

        int mapSize = selectDifficulty();

        GalacticExplorer game = new GalacticExplorer(captainName, mapSize);

        while (game.isRunning()) {
            game.displayGameState();

            if (game.hasSpecialEvent()) {
                handleSpecialEvent(game);
                continue;
            }

            System.out.println("\n" + ANSI_CYAN + "=== КОМАНДЫ ===" + ANSI_RESET);
            System.out.println("1. Двигаться (w/a/s/d)");
            System.out.println("2. Сканировать сектор (f)");
            System.out.println("3. Использовать предмет (u)");
            System.out.println("4. Показать инвентарь (i)");
            System.out.println("5. Решить математическую задачу (m)");
            System.out.println("6. Выйти (q)");
            System.out.print("Выберите действие: ");

            String action = sc.nextLine().toLowerCase();

            switch (action) {
                case "w": case "s": case "a": case "d":
                    handleMovement(game, action);
                    break;
                case "f":
                    game.scanSector();
                    break;
                case "u":
                    useItem(game);
                    break;
                case "i":
                    game.showInventory();
                    break;
                case "m":
                    solveMathChallenge(game);
                    break;
                case "q":
                    System.out.println("Завершение миссии...");
                    game.endGame(false);
                    break;
                default:
                    System.out.println("Неизвестная команда!");
            }

            game.checkGameConditions();

            game.consumeFuel(1);

            if (r.nextInt(100) < 15) {
                game.triggerRandomEvent();
            }

            if (game.shouldPresentMathChallenge()) {
                presentRegularMathChallenge(game);
            }

            TimeUnit.MILLISECONDS.sleep(300); // Небольшая пауза
        }

        showEnding(game);
        sc.close();
    }

    private static void showIntro() {
        System.out.println(ANSI_CYAN + """
            ╔═══════════════════════════════════════════════════════╗
            ║          ГАЛАКТИЧЕСКИЙ ИССЛЕДОВАТЕЛЬ 3000             ║
            ║              Версия 2.0 'Квантовый скачок'            ║
            ╚═══════════════════════════════════════════════════════╝
            """ + ANSI_RESET);

        System.out.println("""
            Год 2250. Вы - капитан исследовательского корабля,
            отправленный на поиски легендарной Квантовой Сферы.

            Особенности:
            • Решайте математические задачи для управления кораблем
            • Собирайте ресурсы и улучшайте оборудование
            • Исследуйте загадочные сектора галактики
            • Сражайтесь с космическими угрозами

            Каждый ход решайте задачи для:
            • Навигации
            • Сканирования
            • Ремонта
            • Сбора ресурсов

            Удачи, капитан! Судьба галактики в ваших руках!
            """);
    }

    private static int selectDifficulty() {
        System.out.println("\n" + ANSI_YELLOW + "=== ВЫБОР СЛОЖНОСТИ ===" + ANSI_RESET);
        System.out.println("1. Новичок (8x8, простые задачи)");
        System.out.println("2. Исследователь (12x12, средние задачи)");
        System.out.println("3. Ветеран (16x16, сложные задачи)");
        System.out.println("4. Легенда (20x20, экспертные задачи)");

        while (true) {
            try {
                System.out.print("Выберите сложность: ");
                int choice = Integer.parseInt(sc.nextLine());
                return switch (choice) {
                    case 1 -> 8;
                    case 2 -> 12;
                    case 3 -> 16;
                    case 4 -> 20;
                    default -> {
                        System.out.println("Выберите от 1 до 4!");
                        yield -1;
                    }
                };
            } catch (NumberFormatException e) {
                System.out.println("Введите число!");
            }
        }
    }

    private static void handleMovement(GalacticExplorer game, String direction) {
        MathChallenge challenge = MathChallengeGenerator.generateNavigationChallenge(game.getDifficulty());
        System.out.println("\n" + ANSI_BLUE + "=== НАВИГАЦИОННАЯ ЗАДАЧА ===" + ANSI_RESET);
        System.out.println(challenge.getQuestion());

        if (solveChallenge(challenge)) {
            int dx = 0, dy = 0;

            switch (direction) {
                case "w" -> dy = -1;
                case "s" -> dy = 1;
                case "a" -> dx = -1;
                case "d" -> dx = 1;
            }

            if (game.move(dx, dy)) {
                System.out.println(ANSI_GREEN + "✓ Движение успешно!" + ANSI_RESET);
                game.exploreCurrentSector();
            } else {
                System.out.println(ANSI_RED + "✗ Невозможно двигаться в этом направлении!" + ANSI_RESET);
            }
        } else {
            System.out.println(ANSI_RED + "✗ Ошибка навигации! Топливо потрачено впустую." + ANSI_RESET);
            game.consumeFuel(5); // Штраф за неправильный ответ
        }
    }

    private static void solveMathChallenge(GalacticExplorer game) {
        System.out.println("\n" + ANSI_PURPLE + "=== ТРЕНИРОВКА МОЗГА ===" + ANSI_RESET);
        System.out.println("Выберите тип задачи:");
        System.out.println("1. Арифметика");
        System.out.println("2. Алгебра");
        System.out.println("3. Геометрия");
        System.out.println("4. Логика");
        System.out.print("Ваш выбор: ");

        try {
            int choice = Integer.parseInt(sc.nextLine());
            MathChallenge challenge = MathChallengeGenerator.generateChallengeByType(choice, game.getDifficulty());

            if (challenge != null) {
                System.out.println("\n" + challenge.getQuestion());
                if (solveChallenge(challenge)) {
                    System.out.println(ANSI_GREEN + "✓ Правильно! Награда: +20 энергии" + ANSI_RESET);
                    game.addEnergy(20);
                    game.addCredits(10);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный ввод!");
        }
    }

    private static boolean solveChallenge(MathChallenge challenge) {
        System.out.print("Ваш ответ: ");
        try {
            double answer = Double.parseDouble(sc.nextLine());
            boolean correct = Math.abs(answer - challenge.getCorrectAnswer()) < 0.001;

            if (correct) {
                System.out.println(ANSI_GREEN + "✓ Верно!" + ANSI_RESET);
                return true;
            } else {
                System.out.println(ANSI_RED + "✗ Неверно! Правильный ответ: " + challenge.getCorrectAnswer() + ANSI_RESET);
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println(ANSI_RED + "✗ Введите число!" + ANSI_RESET);
            return false;
        }
    }

    private static void presentRegularMathChallenge(GalacticExplorer game) {
        MathChallenge challenge = MathChallengeGenerator.generateRegularChallenge(game.getDifficulty());
        System.out.println("\n" + ANSI_YELLOW + "=== ШТАТНАЯ ЗАДАЧА ===" + ANSI_RESET);
        System.out.println("Корабль требует решения задачи для системного контроля:");
        System.out.println(challenge.getQuestion());

        if (solveChallenge(challenge)) {
            System.out.println(ANSI_GREEN + "✓ Системы работают оптимально!" + ANSI_RESET);
            game.addEnergy(10);
        } else {
            System.out.println(ANSI_RED + "✗ Сбой в системе! -10 энергии" + ANSI_RESET);
            game.loseEnergy(10);
        }

        game.resetMathChallengeTimer();
    }

    private static void useItem(GalacticExplorer game) {
        System.out.println("\n" + ANSI_PURPLE + "=== ИНВЕНТАРЬ ===" + ANSI_RESET);
        game.showInventory();

        if (game.getInventory().isEmpty()) {
            System.out.println("Инвентарь пуст!");
            return;
        }

        System.out.print("Введите номер предмета для использования (0 для отмены): ");
        try {
            int choice = Integer.parseInt(sc.nextLine());
            if (choice > 0 && choice <= game.getInventory().size()) {
                MathChallenge challenge = MathChallengeGenerator.generateItemUseChallenge();
                System.out.println("\n" + ANSI_BLUE + "=== ПОДТВЕРЖДЕНИЕ ИСПОЛЬЗОВАНИЯ ===" + ANSI_RESET);
                System.out.println("Решите задачу для активации предмета:");
                System.out.println(challenge.getQuestion());

                if (solveChallenge(challenge)) {
                    game.useItem(choice - 1);
                } else {
                    System.out.println(ANSI_RED + "✗ Не удалось активировать предмет!" + ANSI_RESET);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Неверный ввод!");
        }
    }

    private static void handleSpecialEvent(GalacticExplorer game) {
        System.out.println("\n" + ANSI_YELLOW + "⚠  ОСОБОЕ СОБЫТИЕ ⚠" + ANSI_RESET);
        System.out.println(game.getCurrentEvent());
        game.clearSpecialEvent();
        MathChallenge challenge = MathChallengeGenerator.generateSpecialEventChallenge();
        System.out.println("\nРешите задачу для разрешения ситуации:");
        System.out.println(challenge.getQuestion());

        if (solveChallenge(challenge)) {
            System.out.println(ANSI_GREEN + "✓ Ситуация успешно разрешена!" + ANSI_RESET);
            game.resolveSpecialEvent(true);
        } else {
            System.out.println(ANSI_RED + "✗ Не удалось разрешить ситуацию!" + ANSI_RESET);
            game.resolveSpecialEvent(false);
        }
    }

    private static void showEnding(GalacticExplorer game) {
        System.out.println("\n" + ANSI_CYAN + "═══════════════════════════════════════" + ANSI_RESET);
        System.out.println(ANSI_CYAN + "            ИТОГИ МИССИИ" + ANSI_RESET);
        System.out.println(ANSI_CYAN + "═══════════════════════════════════════" + ANSI_RESET);

        System.out.println("Капитан: " + game.getCaptainName());
        System.out.println("Время миссии: " + game.getTurnCount() + " ходов");
        System.out.println("Исследовано секторов: " + game.getExploredSectors());
        System.out.println("Собрано ресурсов: " + game.getCollectedResources());
        System.out.println("Решено задач: " + game.getMathProblemsSolved());
        System.out.println("Точность решений: " + game.getMathAccuracy() + "%");

        if (game.hasWon()) {
            System.out.println(ANSI_GREEN + "\n🎉 МИССИЯ ВЫПОЛНЕНА!" + ANSI_RESET);
            System.out.println("Вы нашли Квантовую Сферу и спасли галактику!");
            System.out.println("Ваше имя войдет в историю!");
        } else {
            System.out.println(ANSI_RED + "\n💀 МИССИЯ ПРОВАЛЕНА" + ANSI_RESET);
            System.out.println("Галактика погрузится во тьму...");
        }
    }
}
