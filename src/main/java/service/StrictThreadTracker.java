package service;

// Этот класс больше не используется для упражнения 2
// Оставлен для возможного использования в будущих упражнениях
public class StrictThreadTracker {
    // Пустая реализация - больше не отслеживаем потоки динамически
    public static void enable() {}
    public static void disable() {}
    public static void threadCreated(String threadName) {}
    public static void trackWork(String threadName) {}
    public static boolean hasStrictBalancedWork() { return true; }
}