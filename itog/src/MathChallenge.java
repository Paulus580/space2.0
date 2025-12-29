import java.util.Random;

public class MathChallenge {
    private String question;
    private double correctAnswer;
    private int difficulty;
    private String type;

    public MathChallenge(String question, double correctAnswer, int difficulty, String type) {
        this.question = question;
        this.correctAnswer = correctAnswer;
        this.difficulty = difficulty;
        this.type = type;
    }

    public String getQuestion() { return question; }
    public double getCorrectAnswer() { return correctAnswer; }
    public int getDifficulty() { return difficulty; }
    public String getType() { return type; }
}

class MathChallengeGenerator {
    private static final Random random = new Random();

    public static MathChallenge generateNavigationChallenge(int difficulty) {
        int base = 10 * difficulty;
        String[] questionTypes = {
            "Расчет курса: (x + y) × z",
            "Коррекция траектории: √(a² + b²)",
            "Расход топлива: (x × y) / z",
            "Время полета: (a + b + c) / d"
        };

        String type = questionTypes[random.nextInt(questionTypes.length)];
        String question = "";
        double answer = 0;

        switch (type) {
            case "Расчет курса: (x + y) × z":
                int x = random.nextInt(base) + 5;
                int y = random.nextInt(base) + 5;
                int z = random.nextInt(5) + 2;
                question = String.format("Рассчитайте курс: (%d + %d) × %d = ?", x, y, z);
                answer = (x + y) * z;
                break;

            case "Коррекция траектории: √(a² + b²)":
                int a = random.nextInt(base) + 10;
                int b = random.nextInt(base) + 10;
                question = String.format("Коррекция траектории: √(%d² + %d²) = ?", a, b);
                answer = Math.sqrt(a*a + b*b);
                break;

            case "Расход топлива: (x × y) / z":
                int x1 = random.nextInt(base) + 15;
                int y1 = random.nextInt(5) + 1;
                int z1 = random.nextInt(3) + 2;
                question = String.format("Расход топлива: (%d × %d) ÷ %d = ?", x1, y1, z1);
                answer = (double)(x1 * y1) / z1;
                break;

            case "Время полета: (a + b + c) / d":
                int a1 = random.nextInt(base) + 20;
                int b1 = random.nextInt(base) + 20;
                int c1 = random.nextInt(base) + 20;
                int d = random.nextInt(5) + 3;
                question = String.format("Время полета: (%d + %d + %d) ÷ %d = ?", a1, b1, c1, d);
                answer = (double)(a1 + b1 + c1) / d;
                break;
        }

        return new MathChallenge(question, answer, difficulty, "Навигация");
    }

    public static MathChallenge generateScanChallenge(int difficulty) {
        int base = 15 * difficulty;
        int a = random.nextInt(base) + 20;
        int b = random.nextInt(10) + 5;
        int c = random.nextInt(5) + 2;

        String question = "";
        double answer = 0;

        int type = random.nextInt(3);
        switch (type) {
            case 0:
                question = String.format("Сканирование: %d ÷ %d + %d = ?", a, b, c);
                answer = (double)a / b + c;
                break;
            case 1:
                question = String.format("Анализ сигнала: (%d - %d) × %d = ?", a, b, c);
                answer = (a - b) * c;
                break;
            case 2:
                question = String.format("Обработка данных: %d² ÷ %d = ?", a, c);
                answer = (double)(a * a) / c;
                break;
        }

        return new MathChallenge(question, answer, difficulty, "Сканирование");
    }

    public static MathChallenge generateCombatChallenge(int difficulty) {
        int base = 20 * difficulty;
        int a = random.nextInt(base) + 30;
        int b = random.nextInt(base) + 30;
        int c = random.nextInt(10) + 1;

        String question = String.format("Расчет урона: (%d + %d) × %d = ?", a, b, c);
        double answer = (a + b) * c;

        return new MathChallenge(question, answer, difficulty, "Бой");
    }

    public static MathChallenge generateResourceChallenge(int difficulty) {
        int base = 25 * difficulty;
        int resources = random.nextInt(base) + 50;
        int multiplier = random.nextInt(5) + 2;
        int bonus = random.nextInt(20) + 10;

        String question = String.format("Сбор ресурсов: %d × %d + %d = ?", resources, multiplier, bonus);
        double answer = resources * multiplier + bonus;

        return new MathChallenge(question, answer, difficulty, "Ресурсы");
    }

    public static MathChallenge generateRegularChallenge(int difficulty) {
        String[] types = {
            "Системный контроль",
            "Проверка щитов",
            "Диагностика двигателя",
            "Калибровка сенсоров"
        };

        String type = types[random.nextInt(types.length)];
        int a = random.nextInt(20 * difficulty) + 10;
        int b = random.nextInt(10 * difficulty) + 5;
        int c = random.nextInt(5) + 2;

        String question = "";
        double answer = 0;

        switch (random.nextInt(4)) {
            case 0:
                question = String.format("%s: %d × %d - %d = ?", type, a, b, c);
                answer = a * b - c;
                break;
            case 1:
                question = String.format("%s: (%d + %d) ÷ %d = ?", type, a, b, c);
                answer = (double)(a + b) / c;
                break;
            case 2:
                question = String.format("%s: √(%d × %d) = ?", type, a, b);
                answer = Math.sqrt(a * b);
                break;
            case 3:
                question = String.format("%s: %d² - %d = ?", type, a, b);
                answer = a * a - b;
                break;
        }

        return new MathChallenge(question, answer, difficulty, "Регулярная");
    }

    public static MathChallenge generateSpecialEventChallenge() {
        String[] events = {
            "Встреча с инопланетянами",
            "Проход через астероидное поле",
            "Ремонт в открытом космосе",
            "Переговоры с пиратами"
        };

        String event = events[random.nextInt(events.length)];
        int a = random.nextInt(100) + 50;
        int b = random.nextInt(50) + 25;
        int c = random.nextInt(10) + 3;

        String question = String.format("%s: %d ÷ %d + %d = ?", event, a, b, c);
        double answer = (double)a / b + c;

        return new MathChallenge(question, answer, 3, "Особое событие");
    }

    public static MathChallenge generateItemUseChallenge() {
        int a = random.nextInt(50) + 20;
        int b = random.nextInt(20) + 5;
        int c = random.nextInt(10) + 2;

        String question = String.format("Активация предмета: (%d - %d) × %d = ?", a, b, c);
        double answer = (a - b) * c;

        return new MathChallenge(question, answer, 2, "Использование предмета");
    }

    public static MathChallenge generateChallengeByType(int choice, int difficulty) {
        switch (choice) {
            case 1:
                return generateArithmeticChallenge(difficulty);
            case 2:
                return generateAlgebraChallenge(difficulty);
            case 3:
                return generateGeometryChallenge(difficulty);
            case 4:
                return generateLogicChallenge(difficulty);
            default:
                return generateRegularChallenge(difficulty);
        }
    }

    private static MathChallenge generateArithmeticChallenge(int difficulty) {
        int a = random.nextInt(100 * difficulty) + 50;
        int b = random.nextInt(50 * difficulty) + 25;
        int c = random.nextInt(20) + 5;

        String question = String.format("Арифметика: %d + %d × %d = ?", a, b, c);
        double answer = a + b * c;

        return new MathChallenge(question, answer, difficulty, "Арифметика");
    }

    private static MathChallenge generateAlgebraChallenge(int difficulty) {
        int x = random.nextInt(10 * difficulty) + 5;
        int a = random.nextInt(20) + 5;
        int b = random.nextInt(15) + 3;

        String question = String.format("Алгебра: Если x = %d, то %dx + %d = ?", x, a, b);
        double answer = a * x + b;

        return new MathChallenge(question, answer, difficulty, "Алгебра");
    }

    private static MathChallenge generateGeometryChallenge(int difficulty) {
        int a = random.nextInt(10 * difficulty) + 5;
        int b = random.nextInt(8 * difficulty) + 4;

        String question = String.format("Геометрия: Площадь прямоугольника %d × %d = ?", a, b);
        double answer = a * b;

        return new MathChallenge(question, answer, difficulty, "Геометрия");
    }

    private static MathChallenge generateLogicChallenge(int difficulty) {
        int a = random.nextInt(100) + 50;
        int b = random.nextInt(50) + 25;
        int c = random.nextInt(25) + 10;

        String question = String.format("Логика: (%d - %d) ÷ %d = ?", a, b, c);
        double answer = (double)(a - b) / c;

        return new MathChallenge(question, answer, difficulty, "Логика");
    }
}
