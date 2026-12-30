package uav.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

/**
 * 控制台输入输出工具
 */
public class ConsoleUtil {
    private static final Scanner SCANNER = new Scanner(System.in);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private ConsoleUtil() {
    }

    /** 读取一行输入（可为空） */
    public static String read(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    /** 读取必填的一行输入 */
    public static String readRequired(String prompt) {
        while (true) {
            String value = read(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("  输入不能为空，请重新输入！");
        }
    }

    public static int readInt(String prompt) {
        while (true) {
            String value = read(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                System.out.println("  请输入整数！");
            }
        }
    }

    public static double readDouble(String prompt) {
        while (true) {
            String value = read(prompt);
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                System.out.println("  请输入数字！");
            }
        }
    }

    public static LocalDateTime readDateTime(String prompt) {
        while (true) {
            String value = read(prompt + "（格式 yyyy-MM-dd HH:mm）：");
            try {
                return LocalDateTime.parse(value, DATE_TIME);
            } catch (DateTimeParseException e) {
                System.out.println("  时间格式错误，示例：2026-12-21 09:30");
            }
        }
    }

    public static LocalDate readDate(String prompt) {
        while (true) {
            String value = read(prompt + "（格式 yyyy-MM-dd）：");
            try {
                return LocalDate.parse(value, DATE);
            } catch (DateTimeParseException e) {
                System.out.println("  日期格式错误，示例：2026-12-21");
            }
        }
    }

    /** 读取可选日期：直接回车返回 null（由业务层按类型推算） */
    public static LocalDate readDateOptional(String prompt) {
        while (true) {
            String value = read(prompt + "（格式 yyyy-MM-dd，直接回车表示按类型自动推算）：");
            if (value.isEmpty()) {
                return null;
            }
            try {
                return LocalDate.parse(value, DATE);
            } catch (DateTimeParseException e) {
                System.out.println("  日期格式错误，示例：2026-12-21");
            }
        }
    }

    public static boolean confirm(String prompt) {
        String value = read(prompt + "（y/n）：");
        return value.equalsIgnoreCase("y") || value.equalsIgnoreCase("yes");
    }

    /** 格式化为 yyyy-MM-dd HH:mm，空值显示为 — */
    public static String format(LocalDateTime time) {
        return time == null ? "—" : time.format(DATE_TIME);
    }

    /** 格式化为 yyyy-MM-dd，空值显示为 — */
    public static String format(LocalDate date) {
        return date == null ? "—" : date.format(DATE);
    }
}
