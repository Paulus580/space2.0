import java.util.Scanner;

public class Alien extends SpaceObject {
    private boolean friendly;
    private String[] dialogues = {
        "Мы пришли с миром. Реши головоломку.",
        "Докажи свою разумность, пришелец.",
        "Ответь на вопрос, и мы поделимся технологиями."
    };

    public Alien(boolean friendly) {
        super(friendly ? "Дружелюбный инопланетянин" : "Враждебный инопланетянин",
            friendly ? "👽" : "👾",
            friendly ? 20 : 60);
        this.friendly = friendly;
    }

    @Override
    public void interact(GalacticExplorer explorer) {
        Scanner sc = new Scanner(System.in);
        System.out.println("\n" + dialogues[random.nextInt(dialogues.length)]);

        MathChallenge challenge;
        if (friendly) {
            challenge = MathChallengeGenerator.generateChallengeByType(random.nextInt(4) + 1, explorer.getDifficulty());
        } else {
            challenge = MathChallengeGenerator.generateCombatChallenge(explorer.getDifficulty() + 1);
        }

        System.out.println(challenge.getQuestion());
        System.out.print("Ваш ответ: ");

        try {
            double answer = Double.parseDouble(sc.nextLine());

            if (Math.abs(answer - challenge.getCorrectAnswer()) < 0.001) {
                if (friendly) {
                    System.out.println("Инопланетяне довольны! Они дают вам технологии.");
                    explorer.addCredits(100);
                    explorer.addEnergy(30);
                } else {
                    System.out.println("Вражеский корабль уничтожен!");
                }
            } else {
                if (friendly) {
                    System.out.println("Инопланетяне разочарованы...");
                } else {
                    System.out.println("Враг атакует! Корабль поврежден.");
                }
            }
        } catch (Exception e) {
            System.out.println("Неверный ввод! Инопланетяне не поняли вас.");
        }
    }
}
