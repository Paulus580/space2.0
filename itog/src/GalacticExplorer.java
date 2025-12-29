import java.util.*;

public class GalacticExplorer {
    private final String captainName;
    private final int mapSize;
    private final int difficulty;
    private int x, y;
    private int fuel = 100;
    private int hull = 100;
    private int energy = 50;
    private int credits = 100;
    private int turnCount = 0;
    private int exploredSectors = 0;
    private int collectedResources = 0;
    private int mathProblemsSolved = 0;
    private int mathProblemsAttempted = 0;

    private boolean[][] discovered;
    private Sector[][] galaxy;
    private List<String> inventory;
    private List<String> upgrades;
    private boolean gameRunning = true;
    private boolean hasWon = false;
    private String currentEvent = null;
    private int mathChallengeTimer = 0;

    private Random r = new Random();
    private static final String SHIP = "🚀";
    private static final String UNKNOWN = "░░";
    private static final String EMPTY = "··";
    private static final String ASTEROID = "☄️";
    private static final String PLANET = "🪐";
    private static final String STAR = "⭐";
    private static final String WORMHOLE = "🌀";
    private static final String ENEMY = "👾";
    private static final String RESOURCE = "💎";
    private static final String BOSS = "🐉";
    private static final String ARTIFACT = "🔮";
    private static final String BASE = "🏰";

    public GalacticExplorer(String captainName, int mapSize) {
        this.captainName = captainName;
        this.mapSize = mapSize;
        this.difficulty = calculateDifficulty(mapSize);
        this.x = mapSize / 2;
        this.y = mapSize / 2;

        this.discovered = new boolean[mapSize][mapSize];
        this.galaxy = new Sector[mapSize][mapSize];
        this.inventory = new ArrayList<>();
        this.upgrades = new ArrayList<>();

        initializeGalaxy();
        discoverCurrentArea();

        inventory.add("Аптечка (+30 HP)");
        inventory.add("Топливный бак (+50 топлива)");
        inventory.add("Энергетический щит");
        upgrades.add("Базовые сенсоры");
    }

    private int calculateDifficulty(int mapSize) {
        return switch (mapSize) {
            case 8 -> 1;
            case 12 -> 2;
            case 16 -> 3;
            case 20 -> 4;
            default -> 2;
        };
    }

    private void initializeGalaxy() {
        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                galaxy[i][j] = generateRandomSector(i, j);
            }
        }

        galaxy[y][x] = new Sector("Стартовая база", BASE, 0, true);

        placeSpecialObjects();
    }

    private Sector generateRandomSector(int y, int x) {
        int roll = r.nextInt(100);

        if (roll < 30) return new Sector("Пустое пространство", EMPTY, 0, true);
        if (roll < 50) return new Sector("Астероидное поле", ASTEROID, r.nextInt(10, 30), false);
        if (roll < 65) return new Sector("Планета", PLANET, r.nextInt(20, 50), true);
        if (roll < 75) return new Sector("Звезда", STAR, r.nextInt(30, 60), false);
        if (roll < 80) return new Sector("Космическая станция", BASE, 0, true);
        if (roll < 85) return new Sector("Червоточина", WORMHOLE, r.nextInt(40, 80), true);
        if (roll < 90) return new Sector("Враждебный корабль", ENEMY, r.nextInt(50, 100), false);
        if (roll < 95) return new Sector("Ресурсный астероид", RESOURCE, r.nextInt(10, 40), true);
        return new Sector("Загадочный объект", "❓", r.nextInt(20, 60), r.nextBoolean());
    }

    private void placeSpecialObjects() {
        // Планета с артефактом
        int ax = r.nextInt(mapSize);
        int ay = r.nextInt(mapSize);
        galaxy[ay][ax] = new Sector("Древняя планета с артефактом", ARTIFACT, 100, true);

        int bx, by;
        do {
            bx = r.nextInt(mapSize);
            by = r.nextInt(mapSize);
        } while (Math.abs(bx - x) < 3 && Math.abs(by - y) < 3);
        galaxy[by][bx] = new Sector("Логово Левиафана", BOSS, 500, false);

        for (int i = 0; i < 3; i++) {
            int hx = r.nextInt(mapSize);
            int hy = r.nextInt(mapSize);
            if (galaxy[hy][hx].icon.equals(EMPTY)) {
                galaxy[hy][hx] = new Sector("Черная дыра", "⚫", 999, false);
            }
        }
    }

    private void discoverCurrentArea() {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                int ny = y + dy;
                int nx = x + dx;
                if (ny >= 0 && ny < mapSize && nx >= 0 && nx < mapSize) {
                    discovered[ny][nx] = true;
                }
            }
        }
    }

    public void displayGameState() {
        System.out.println("\n═".repeat(50));
        System.out.printf("Капитан: %s | Ход: %d | Ресурсы: %d%n",
            captainName, turnCount, collectedResources);
        System.out.printf("Топливо: %d | Корпус: %d | Энергия: %d | Кредиты: %d%n",
            fuel, hull, energy, credits);
        System.out.println("Сложность: " + getDifficultyName());
        System.out.println("═".repeat(50));

        for (int i = 0; i < mapSize; i++) {
            for (int j = 0; j < mapSize; j++) {
                if (i == y && j == x) {
                    System.out.print(SHIP + " ");
                } else if (discovered[i][j]) {
                    System.out.print(galaxy[i][j].icon + " ");
                } else {
                    System.out.print("░░ ");
                }
            }
            System.out.println();
        }

        System.out.println("\nТекущий сектор: " + galaxy[y][x].description);
        if (galaxy[y][x].hasResources) {
            System.out.println("Ресурсы доступны: " + galaxy[y][x].resourceValue);
        }
    }

    public boolean move(int dx, int dy) {
        int newX = x + dx;
        int newY = y + dy;

        if (newX < 0 || newX >= mapSize || newY < 0 || newY >= mapSize) {
            return false;
        }

        if (fuel <= 0) {
            System.out.println("Недостаточно топлива!");
            return false;
        }

        if (galaxy[newY][newX].icon.equals("⚫")) {
            System.out.println("Черная дыра затягивает ваш корабль!");
            hull -= 50;
            return true;
        }

        x = newX;
        y = newY;
        turnCount++;
        fuel -= 2;
        mathChallengeTimer++;
        discoverCurrentArea();
        return true;
    }

    public void exploreCurrentSector() {
        Sector current = galaxy[y][x];
        discovered[y][x] = true;
        exploredSectors++;

        System.out.println("\nИсследование сектора...");

        MathChallenge challenge = MathChallengeGenerator.generateScanChallenge(difficulty);
        System.out.println("Решите задачу для сканирования сектора:");
        System.out.println(challenge.getQuestion());

        Scanner sc = new Scanner(System.in);
        System.out.print("Ваш ответ: ");

        try {
            double answer = Double.parseDouble(sc.nextLine());
            mathProblemsAttempted++;

            if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                System.out.println("✓ Сканирование успешно!");
                mathProblemsSolved++;
                handleSectorExploration(current, true);
            } else {
                System.out.println("✗ Ошибка сканирования!");
                handleSectorExploration(current, false);
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Неверный ввод! Сканирование прервано.");
            handleSectorExploration(current, false);
        }
    }

    private void handleSectorExploration(Sector sector, boolean success) {
        if (!success) {
            hull -= 10;
            System.out.println("Корпус поврежден: -10 HP");
            return;
        }

        switch (sector.icon) {
            case ASTEROID:
                if (r.nextBoolean()) {
                    System.out.println("Столкновение с астероидом!");
                    hull -= 20;
                    System.out.println("Корпус поврежден: -20 HP");
                } else {
                    System.out.println("Удачно пролетели астероидное поле");
                }
                break;

            case PLANET:
                System.out.println("Планета обнаружена! Можно собрать ресурсы.");
                if (sector.hasResources) {
                    collectResources(sector.resourceValue);
                }
                break;

            case ENEMY:
                System.out.println("Вражеский корабль атакует!");
                if (initiateCombat()) {
                    System.out.println("Враг уничтожен!");
                    credits += 50;
                } else {
                    System.out.println("Вы отступили!");
                }
                break;

            case RESOURCE:
                System.out.println("Богатые ресурсы обнаружены!");
                collectResources(sector.resourceValue);
                break;

            case WORMHOLE:
                System.out.println("Червоточина телепортирует вас!");
                x = r.nextInt(mapSize);
                y = r.nextInt(mapSize);
                fuel += 30;
                System.out.println("Топливо пополнено: +30");
                break;

            case BASE:
                System.out.println("Дружественная станция!");
                hull = Math.min(100, hull + 30);
                fuel = Math.min(100, fuel + 40);
                energy = Math.min(100, energy + 20);
                System.out.println("Ремонт и пополнение запасов!");
                break;

            case ARTIFACT:
                System.out.println("Вы нашли Квантовую Сферу!");
                hasWon = true;
                endGame(true);
                break;

            case BOSS:
                System.out.println("ЛЕВИАФАН ПРОБУДИЛСЯ!");
                if (initiateBossFight()) {
                    System.out.println("Левиафан повержен!");
                    credits += 1000;
                } else {
                    System.out.println("Левиафан уничтожает ваш корабль...");
                    endGame(false);
                }
                break;
        }
    }

    private boolean initiateCombat() {
        MathChallenge challenge = MathChallengeGenerator.generateCombatChallenge(difficulty);
        System.out.println("Решите задачу для расчета атаки:");
        System.out.println(challenge.getQuestion());

        Scanner sc = new Scanner(System.in);
        System.out.print("Ваш ответ: ");

        try {
            double answer = Double.parseDouble(sc.nextLine());
            mathProblemsAttempted++;

            if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                System.out.println("✓ Точный выстрел!");
                mathProblemsSolved++;
                energy -= 15;
                return true;
            } else {
                System.out.println("✗ Промах! Враг контратакует!");
                hull -= 30;
                return false;
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Неверный ввод! Автоматическое отступление.");
            hull -= 20;
            return false;
        }
    }

    private boolean initiateBossFight() {
        System.out.println("""
            ⚔️ БИТВА С ЛЕВИАФАНОМ ⚔️

            Решайте задачи для нанесения урона!
            Каждая правильная задача = 100 урона
            Нужно решить 5 задач для победы!
            """);

        int bossHP = 500;
        int problemsSolved = 0;

        for (int i = 0; i < 5; i++) {
            MathChallenge challenge = MathChallengeGenerator.generateCombatChallenge(difficulty + 2);
            System.out.printf("\nЗадача %d: %s%n", i + 1, challenge.getQuestion());

            Scanner sc = new Scanner(System.in);
            System.out.print("Ваш ответ: ");

            try {
                double answer = Double.parseDouble(sc.nextLine());
                mathProblemsAttempted++;

                if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                    System.out.println("✓ Попадание! -100 HP Левиафану");
                    mathProblemsSolved++;
                    problemsSolved++;
                    bossHP -= 100;
                } else {
                    System.out.println("✗ Промах! Левиафан атакует!");
                    hull -= 40;
                }
            } catch (NumberFormatException e) {
                System.out.println("✗ Неверный ввод! Левиафан атакует!");
                hull -= 40;
            }

            if (bossHP <= 0) break;
            if (hull <= 0) return false;
        }

        return bossHP <= 0;
    }

    public void scanSector() {
        if (energy < 10) {
            System.out.println("Недостаточно энергии для сканирования!");
            return;
        }

        MathChallenge challenge = MathChallengeGenerator.generateScanChallenge(difficulty);
        System.out.println("Решите задачу для калибровки сенсоров:");
        System.out.println(challenge.getQuestion());

        Scanner sc = new Scanner(System.in);
        System.out.print("Ваш ответ: ");

        try {
            double answer = Double.parseDouble(sc.nextLine());
            mathProblemsAttempted++;

            if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                System.out.println("✓ Сенсоры откалиброваны!");
                mathProblemsSolved++;
                energy -= 10;

                for (int dy = -2; dy <= 2; dy++) {
                    for (int dx = -2; dx <= 2; dx++) {
                        int ny = y + dy;
                        int nx = x + dx;
                        if (ny >= 0 && ny < mapSize && nx >= 0 && nx < mapSize) {
                            discovered[ny][nx] = true;
                        }
                    }
                }
                System.out.println("Область сканирована!");
            } else {
                System.out.println("✗ Ошибка калибровки! Энергия потрачена впустую.");
                energy -= 10;
            }
        } catch (NumberFormatException e) {
            System.out.println("✗ Неверный ввод! Сканирование отменено.");
        }
    }

    private void collectResources(int amount) {
        if (galaxy[y][x].hasResources) {
            MathChallenge challenge = MathChallengeGenerator.generateResourceChallenge(difficulty);
            System.out.println("Решите задачу для оптимизации сбора:");
            System.out.println(challenge.getQuestion());

            Scanner sc = new Scanner(System.in);
            System.out.print("Ваш ответ: ");

            try {
                double answer = Double.parseDouble(sc.nextLine());
                mathProblemsAttempted++;

                if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                    mathProblemsSolved++;
                    int bonus = (int)(amount * 0.3); // Бонус за правильный ответ
                    collectedResources += amount + bonus;
                    credits += (amount + bonus) / 2;
                    System.out.printf("✓ Эффективный сбор! Ресурсы: %d (+%d бонус) | Кредиты: +%d%n",
                        amount, bonus, (amount + bonus) / 2);
                } else {
                    collectedResources += amount;
                    credits += amount / 2;
                    System.out.printf("Ресурсы собраны: %d | Кредиты: +%d%n", amount, amount / 2);
                }
                galaxy[y][x].hasResources = false;
            } catch (NumberFormatException e) {
                System.out.println("✗ Неверный ввод! Базовый сбор ресурсов.");
                collectedResources += amount;
                galaxy[y][x].hasResources = false;
            }
        }
    }

    public void showInventory() {
        if (inventory.isEmpty()) {
            System.out.println("Инвентарь пуст!");
            return;
        }

        System.out.println("\n=== ИНВЕНТАРЬ ===");
        for (int i = 0; i < inventory.size(); i++) {
            System.out.printf("%d. %s%n", i + 1, inventory.get(i));
        }

        if (!upgrades.isEmpty()) {
            System.out.println("\n=== УЛУЧШЕНИЯ ===");
            for (String upgrade : upgrades) {
                System.out.println("✓ " + upgrade);
            }
        }
    }

    public void useItem(int index) {
        if (index < 0 || index >= inventory.size()) return;

        String item = inventory.get(index);
        System.out.println("Используется: " + item);

        if (item.contains("Аптечка")) {
            hull = Math.min(100, hull + 30);
            System.out.println("Корпус восстановлен на 30 HP");
        } else if (item.contains("Топливный бак")) {
            fuel = Math.min(100, fuel + 50);
            System.out.println("Топливо пополнено на 50 единиц");
        } else if (item.contains("Энергетический щит")) {
            System.out.println("Щит активирован! Следующие 3 атаки будут заблокированы");
            upgrades.add("Энергетический щит (3 хода)");
        }

        inventory.remove(index);
    }

    public void consumeFuel(int amount) {
        fuel -= amount;
        mathChallengeTimer++;
        if (fuel <= 0) {
            System.out.println("Топливо закончилось! Дрейф в космосе...");
            fuel = 0;
            hull -= 5;
        }
    }

    public void triggerRandomEvent() {
        int event = r.nextInt(10);
        switch (event) {
            case 0:
                currentEvent = "Корабль-призрак предлагает торговать";
                break;
            case 1:
                currentEvent = "Обнаружен дрейфующий грузовой корабль";
                break;
            case 2:
                currentEvent = "Солнечная вспышка! Потеря энергии";
                energy -= 20;
                break;
            case 3:
                currentEvent = "Инопланетный артефакт излучает энергию";
                energy += 30;
                break;
            case 4:
                currentEvent = "Космические пираты требуют выкуп!";
                credits -= 50;
                break;
        }
    }

    public void checkGameConditions() {
        if (hull <= 0) {
            System.out.println("Корабль разрушен!");
            endGame(false);
        }

        if (fuel <= 0 && energy <= 0) {
            System.out.println("Корабль обездвижен в космосе!");
            endGame(false);
        }

        if (exploredSectors >= mapSize * mapSize * 0.7) {
            System.out.println("Галактика исследована на 70%!");
            credits += 500;
        }
    }

    public void endGame(boolean victory) {
        gameRunning = false;
        hasWon = victory;
    }

    public void addEnergy(int amount) {
        energy = Math.min(100, energy + amount);
    }

    public void addCredits(int amount) {
        credits += amount;
    }

    public void loseEnergy(int amount) {
        energy -= amount;
        if (energy < 0) energy = 0;
    }

    public boolean isRunning() { return gameRunning; }
    public boolean hasWon() { return hasWon; }
    public boolean hasSpecialEvent() { return currentEvent != null; }
    public String getCurrentEvent() { return currentEvent; }
    public String getCaptainName() { return captainName; }
    public int getTurnCount() { return turnCount; }
    public int getExploredSectors() { return exploredSectors; }
    public int getCollectedResources() { return collectedResources; }
    public int getMathProblemsSolved() { return mathProblemsSolved; }
    public double getMathAccuracy() {
        if (mathProblemsAttempted == 0) return 0;
        return Math.round((double)mathProblemsSolved / mathProblemsAttempted * 1000) / 10.0;
    }
    public List<String> getInventory() { return inventory; }
    public int getDifficulty() { return difficulty; }

    public String getDifficultyName() {
        return switch (difficulty) {
            case 1 -> "Новичок";
            case 2 -> "Исследователь";
            case 3 -> "Ветеран";
            case 4 -> "Легенда";
            default -> "Стандарт";
        };
    }

    public boolean shouldPresentMathChallenge() {
        return mathChallengeTimer >= 3; // Каждые 3 хода
    }

    public void resetMathChallengeTimer() {
        mathChallengeTimer = 0;
    }

    public void clearSpecialEvent() { currentEvent = null; }
    public void resolveSpecialEvent(boolean success) {
        if (success) {
            System.out.println("Событие разрешено успешно!");
            credits += r.nextInt(20, 51);
            energy += 10;
        } else {
            System.out.println("Не удалось разрешить событие!");
            hull -= 10;
        }
        clearSpecialEvent();
    }
}

class Sector {
    String description;
    String icon;
    int resourceValue;
    boolean hasResources;

    Sector(String description, String icon, int resourceValue, boolean hasResources) {
        this.description = description;
        this.icon = icon;
        this.resourceValue = resourceValue;
        this.hasResources = hasResources;
    }
}
