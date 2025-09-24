class AnimalThread extends Thread {
    private String animalName;
    private int meters;
    private static final int RACE_DISTANCE = 100;
    private static final Object lock = new Object();

    public AnimalThread(String name, int priority) {
        this.animalName = name;
        this.setPriority(priority);
        this.meters = 0;
    }

    @Override
    public void run() {
        System.out.println(animalName + " начинает гонку! Приоритет: " + getPriority());

        while (meters < RACE_DISTANCE) {
            // Бежим случайное количество метров (от 1 до 5)
            int step = (int) (Math.random() * 5) + 1;
            meters += step;

            synchronized (lock) {
                System.out.println(animalName + " пробежал(а) " + meters + " метров");
            }

            try {
                // Задержка зависит от приоритета - чем выше приоритет, тем меньше задержка
                Thread.sleep(100 - (getPriority() * 5));
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }

        System.out.println("*** " + animalName + " финишировал(а)! ***");
    }

    public int getMeters() {
        return meters;
    }

    public String getAnimalName() {
        return animalName;
    }
}
public class RabbitAndTurtle {
    private static final int RACE_DISTANCE = 100;
    private static final int CHECK_INTERVAL = 500; // проверка каждые 500 мс

    public static void main(String[] args) {
        // Создаем потоки с начальными приоритетами
        AnimalThread rabbit = new AnimalThread("Кролик", Thread.MIN_PRIORITY);
        AnimalThread turtle = new AnimalThread("Черепаха", Thread.MAX_PRIORITY);

        System.out.println("=== СТАРТ ГОНКИ ===");
        System.out.println("Начальные приоритеты:");
        System.out.println("Кролик: " + rabbit.getPriority());
        System.out.println("Черепаха: " + turtle.getPriority());
        System.out.println("Дистанция: " + RACE_DISTANCE + " метров\n");

        // Запускаем потоки
        rabbit.start();
        turtle.start();

        // Поток для мониторинга и изменения приоритетов
        Thread priorityManager = new Thread(() -> {
            while (rabbit.isAlive() && turtle.isAlive()) {
                try {
                    Thread.sleep(CHECK_INTERVAL);

                    int rabbitMeters = rabbit.getMeters();
                    int turtleMeters = turtle.getMeters();

                    System.out.println("\n--- СТАТУС ГОНКИ ---");
                    System.out.println("Кролик: " + rabbitMeters + " м");
                    System.out.println("Черепаха: " + turtleMeters + " м");

                    // Динамическое изменение приоритетов
                    if (rabbitMeters > turtleMeters) {
                        // Если кролик впереди - увеличиваем приоритет черепахе
                        if (turtle.getPriority() < Thread.MAX_PRIORITY) {
                            turtle.setPriority(turtle.getPriority() + 1);
                            rabbit.setPriority(Math.max(Thread.MIN_PRIORITY, rabbit.getPriority() - 1));
                            System.out.println("Черепаха ускоряется! Новые приоритеты:");
                            System.out.println("Кролик: " + rabbit.getPriority() + ", Черепаха: " + turtle.getPriority());
                        }
                    } else if (turtleMeters > rabbitMeters) {
                        // Если черепаха впереди - увеличиваем приоритет кролику
                        if (rabbit.getPriority() < Thread.MAX_PRIORITY) {
                            rabbit.setPriority(rabbit.getPriority() + 1);
                            turtle.setPriority(Math.max(Thread.MIN_PRIORITY, turtle.getPriority() - 1));
                            System.out.println("Кролик ускоряется! Новые приоритеты:");
                            System.out.println("Кролик: " + rabbit.getPriority() + ", Черепаха: " + turtle.getPriority());
                        }
                    }

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        });

        priorityManager.start();

        // Ждем завершения гонки
        try {
            rabbit.join();
            turtle.join();
            priorityManager.interrupt(); // останавливаем менеджер приоритетов
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("\n=== ГОНКА ЗАВЕРШЕНА ===");
    }
}