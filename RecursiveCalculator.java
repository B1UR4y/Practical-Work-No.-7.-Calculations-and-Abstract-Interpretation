import java.util.Scanner;
import java.util.function.Supplier;

/**
 * Вычислитель функции f(x) = 2^(x^2) для варианта 9.
 * Вычисления выполняются с помощью примитивной рекурсии и суперпозиции.
 */
public final class RecursiveCalculator {
    // Запрещаем создание экземпляров: все методы вычислителя статические.
    private RecursiveCalculator() {}

    // Функция нуля Z() = 0. Используется в базовых случаях рекурсии.
    private static int zero() {
        return 0;
    }

    // Функция следования S(n) = n + 1.
    private static int successor(int n) {
        return n + 1;
    }

    // Функция предшественника P(0) = 0, P(n + 1) = n.
    // Уменьшает натуральный аргумент рекурсии до нуля.
    private static int predecessor(int n) {
        return n == 0 ? zero() : n - 1;
    }

    // Получаем модуль целого числа без использования Math.abs.
    private static int magnitude(int x) {
        // Неотрицательный аргумент уже является натуральным числом или нулем.
        if (x >= 0) {
            return x;
        }
        // Для отрицательного x приближаемся к нулю, увеличивая x на единицу.
        // При возврате из рекурсии считаем число выполненных шагов.
        return successor(magnitude(successor(x)));
    }

    // Представление результата одного шага хвостовой рекурсии:
    // готовое значение или отложенный рекурсивный вызов.
    private sealed interface Call permits Done, More {}

    // Базовый случай рекурсии: готовое числовое значение.
    private record Done(int value) implements Call {}

    // Рекурсивный случай: следующий вызов хранится до его выполнения.
    private record More(Supplier<Call> next) implements Call {}

    // Выполняем отложенные рекурсивные вызовы до получения результата Done.
    // Такой прием предотвращает переполнение стека при большой глубине рекурсии.
    private static int evaluate(Call call) {
        while (call instanceof More more) {
            call = more.next().get();
        }
        return ((Done) call).value();
    }

    // Хвостовая форма рекурсивного сложения: A(a, 0) = a,
    // A(a, b + 1) = A(S(a), b).
    private static Call addRec(int a, int b) {
        if (b == 0) {
            return new Done(a);
        }
        // Сумма аргументов сохраняется: увеличиваем a и уменьшаем b на единицу.
        return new More(() -> addRec(successor(a), predecessor(b)));
    }

    // Запускаем рекурсивное сложение и получаем готовое значение суммы.
    private static int add(int a, int b) {
        return evaluate(addRec(a, b));
    }

    // Умножение посредством повторного сложения:
    // M(a, 0) = 0, M(a, b + 1) = A(M(a, b), a).
    private static int multiply(int a, int b) {
        if (b == 0) {
            return zero();
        }
        return add(multiply(a, predecessor(b)), a);
    }

    // Возведение числа 2 в степень: E(0) = 1,
    // E(n + 1) = A(E(n), E(n)).
    private static int powerOfTwo(int n) {
        if (n == 0) {
            return successor(zero());
        }
        // Вычисляем предыдущую степень один раз и удваиваем ее сложением.
        int previous = powerOfTwo(predecessor(n));
        return add(previous, previous);
    }

    // Вычисляем f(x) суперпозицией вспомогательных рекурсивных функций.
    public static int calculate(int x) {
        // При |x| >= 6 результат не помещается в int.
        // Проверка до вычисления модуля исключает также переполнение для MIN_VALUE.
        if (x < -5 || x > 5) {
            throw new ArithmeticException("result is outside int range");
        }
        int n = magnitude(x);
        // Квадрат модуля равен квадрату исходного целого числа.
        return powerOfTwo(multiply(n, n));
    }

    // Преобразуем строку в целое число, вычисляем функцию и выводим результат.
    private static void process(String input) {
        int x;
        try {
            x = Integer.parseInt(input.strip());
        } catch (NumberFormatException e) {
            // Некорректная запись числа или аргумент вне диапазона int.
            System.out.printf("ERROR: invalid int: %s%n", input);
            return;
        }
        try {
            System.out.printf("f(%d) = %d%n", x, calculate(x));
        } catch (ArithmeticException e) {
            // Аргумент представим, но результат функции не помещается в int.
            System.out.printf("f(%d): ERROR: %s%n", x, e.getMessage());
        }
    }

    // Точка входа: принимаем числа из аргументов командной строки или стандартного ввода.
    public static void main(String[] args) {
        if (args.length > 0) {
            for (String arg : args) {
                process(arg);
            }
        } else {
            // При отсутствии аргументов считываем по одному числу в строке до конца ввода.
            try (Scanner scanner = new Scanner(System.in)) {
                while (scanner.hasNextLine()) {
                    process(scanner.nextLine());
                }
            }
        }
    }
}
