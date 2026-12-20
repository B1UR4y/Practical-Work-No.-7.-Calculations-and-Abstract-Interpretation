import java.util.Scanner;

/**
 * Пример процедуры для абстрактной интерпретации знаков переменных.
 * Вычисляет стоимость трех одинаковых товаров со скидкой в стоимость одного товара.
 */
public final class SignAnalysisExample {
    // Запрещаем создание экземпляров класса: методы статические.
    private SignAnalysisExample() {}

    // Вычисляем итоговую стоимость после применения скидки.
    public static long calculateBalance(int x) {
        // Расширяем тип до long перед отрицанием, чтобы избежать переполнения для MIN_VALUE.
        long raw = x;
        long magnitude;
        // Получаем неотрицательный модуль исходного числа через две ветви.
        if (raw < 0) {
            magnitude = -raw;
        } else {
            magnitude = raw;
        }
        // Стоимость одного товара всегда положительна, даже если исходное число равно нулю.
        long unit = magnitude + 1;
        // Скидка на один товар задается отрицательным числом.
        long discount = -unit;
        // Начальная сумма и счетчик учтенных товаров равны нулю.
        long total = 0;
        int i = 0;
        // Суммируем стоимость трех товаров; счетчик используется в условии цикла.
        while (i < 3) {
            total = total + unit;
            i = i + 1;
        }
        // Прибавляем отрицательную скидку к суммарной стоимости товаров.
        long balance = total + discount;
        return balance;
    }

    // Преобразуем введенную строку в int и выводим результат вычисления.
    private static void process(String input) {
        try {
            int x = Integer.parseInt(input.strip());
            System.out.println("x = " + x
                    + ", balance = " + calculateBalance(x));
        } catch (NumberFormatException e) {
            // Некорректный ввод не завершает работу программы.
            System.out.println("ERROR: invalid int: " + input);
        }
    }

    // Точка входа для запуска
    public static void main(String[] args) {
        if (args.length > 0) {
            for (String arg : args) {
                process(arg);
            }
        } else {
            // Считываем по одному числу из стандартного ввода.
            // Пустая строка завершает программу.
            try (Scanner scanner = new Scanner(System.in)) {
                while (true) {
                    System.out.print("Enter x (empty line to exit): ");
                    System.out.flush();
                    if (!scanner.hasNextLine()) {
                        break;
                    }
                    String input = scanner.nextLine().strip();
                    if (input.isEmpty()) {
                        break;
                    }
                    process(input);
                }
            }
        }
    }
}
