import java.util.Random;

public abstract class SpaceObject {
    protected int x, y;
    protected String name;
    protected String icon;
    protected int power;
    protected Random random;

    public SpaceObject(String name, String icon, int power) {
        this.name = name;
        this.icon = icon;
        this.power = power;
        this.random = new Random();
    }

    public abstract void interact(GalacticExplorer explorer);

    public String scan() {
        return String.format("%s - Уровень угрозы: %d", name, power);
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public String getIcon() { return icon; }
    public String getName() { return name; }
}

class BlackHole extends SpaceObject {
    public BlackHole() {
        super("Черная дыра", "⚫", 999);
    }

    @Override
    public void interact(GalacticExplorer explorer) {
        System.out.println("Гравитация черной дыры затягивает корабль!");
        if (random.nextInt(100) < 30) {
            System.out.println("Чудом удалось вырваться!");
        } else {
            System.out.println("Корабль потерян в сингулярности...");
        }
    }
}

class AncientArtifact extends SpaceObject {
    public AncientArtifact() {
        super("Древний артефакт", "🔮", 0);
    }

    @Override
    public void interact(GalacticExplorer explorer) {
        System.out.println("Артефакт излучает странную энергию...");
        int effect = random.nextInt(3);
        switch (effect) {
            case 0 -> {
                System.out.println("Вы чувствуете прилив сил! +50 энергии");
            }
            case 1 -> {
                System.out.println("Артефакт открывает портал!");
            }
            case 2 -> {
                System.out.println("Артефакт активирует защитные системы!");
            }
        }
    }
}
