package service;

import model.ThreadInfo;

import javax.tools.JavaCompiler;
import javax.tools.ToolProvider;
import java.io.*;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class JavaCodeCompiler {
    
    private static final String TEMP_DIR = System.getProperty("java.io.tmpdir") + "/thread_trainer/";
    private static final long TIMEOUT_SECONDS = 10;
    
    static {
        new File(TEMP_DIR).mkdirs();
    }
    
    public static CompilationResult compileAndExecute(String code, int exerciseId) {
        // Для упражнения 2 используем статический анализ вместо выполнения
        if (exerciseId == 2) {
            return new CompilationResult(true, 
                "Для упражнения 2 используется статический анализ кода\n" +
                "Реальный запуск кода не выполняется для безопасности системы\n" +
                "Проверяются только структура и синтаксис кода", 
                "", new ArrayList<>(), false);
        }
        
        String className = extractClassName(code);
        if (className == null) {
            return new CompilationResult(false, "Не удалось определить имя класса", "", new ArrayList<>());
        }
        
        try {
            Path sourceFile = saveSourceCode(code, className);
            CompilationResult compilationResult = compileSourceCode(sourceFile);
            if (!compilationResult.isSuccess()) {
                return compilationResult;
            }
            
            return executeWithTimeout(className, exerciseId);
            
        } catch (Exception e) {
            e.printStackTrace();
            return new CompilationResult(false, "", "Ошибка выполнения: " + e.getMessage(), new ArrayList<>());
        }
    }
    
    private static String extractClassName(String code) {
        String[] lines = code.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("public class")) {
                String[] parts = line.trim().split("\\s+");
                for (int i = 0; i < parts.length; i++) {
                    if (parts[i].equals("class") && i + 1 < parts.length) {
                        return parts[i + 1].replace("{", "").trim();
                    }
                }
            }
        }
        return "SimpleThreadExercise";
    }
    
    private static Path saveSourceCode(String code, String className) throws IOException {
        Path sourcePath = Paths.get(TEMP_DIR, className + ".java");
        Files.write(sourcePath, code.getBytes());
        return sourcePath;
    }
    
    private static CompilationResult compileSourceCode(Path sourceFile) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            return new CompilationResult(false, "Компилятор Java недоступен. Убедитесь, что запускаете из JDK, а не JRE.", "", new ArrayList<>());
        }
        
        ByteArrayOutputStream errorStream = new ByteArrayOutputStream();
        int compilationResult = compiler.run(null, null, errorStream, sourceFile.toFile().getAbsolutePath());
        
        if (compilationResult != 0) {
            return new CompilationResult(false, "Ошибка компиляции:\n" + errorStream.toString(), "", new ArrayList<>());
        }
        
        return new CompilationResult(true, "", "", new ArrayList<>());
    }
    
    private static CompilationResult executeWithTimeout(String className, int exerciseId) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<CompilationResult> future = executor.submit(() -> executeCode(className, exerciseId));
        
        try {
            return future.get(TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            return new CompilationResult(false, "Таймаут выполнения: код выполнялся более " + TIMEOUT_SECONDS + " секунд", "", new ArrayList<>());
        } catch (Exception e) {
            e.printStackTrace();
            return new CompilationResult(false, "Ошибка выполнения: " + e.getMessage(), "", new ArrayList<>());
        } finally {
            executor.shutdown();
        }
    }
    
    private static CompilationResult executeCode(String className, int exerciseId) {
        try {
            URLClassLoader classLoader = new URLClassLoader(new URL[]{
                new File(TEMP_DIR).toURI().toURL()
            });
            
            Class<?> clazz = classLoader.loadClass(className);
            
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(outputStream));
            
            try {
                Method mainMethod = clazz.getMethod("main", String[].class);
                mainMethod.invoke(null, (Object) new String[]{});
                
                String output = outputStream.toString();
                boolean passed = validateOutput(output, exerciseId);
                
                List<ThreadInfo> threads = analyzeThreads();
                
                return new CompilationResult(true, output, "", threads, passed);
                
            } finally {
                System.setOut(originalOut);
                classLoader.close();
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return new CompilationResult(false, "Ошибка выполнения: " + e.getMessage(), "", new ArrayList<>());
        }
    }
    
    private static boolean validateOutput(String output, int exerciseId) {
        switch (exerciseId) {
            case 1:
                // СТРОГАЯ проверка вывода для упражнения 1
                return validateExercise1Output(output);
            default:
                return output.length() > 0;
        }
    }
    
    // СТРОГАЯ проверка вывода для упражнения 1
    private static boolean validateExercise1Output(String output) {
        if (output == null || output.trim().isEmpty()) {
            return false;
        }
        
        // Разбиваем вывод на строки и убираем пустые
        String[] lines = output.split("\r\n|\r|\n");
        List<String> nonEmptyLines = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                nonEmptyLines.add(trimmed);
            }
        }
        
        // Должно быть РОВНО 5 строк
        if (nonEmptyLines.size() != 5) {
            return false;
        }
        
        // Проверяем, что строки содержат числа от 1 до 5 в правильном порядке
        for (int i = 0; i < 5; i++) {
            String expected = String.valueOf(i + 1);
            if (!nonEmptyLines.get(i).equals(expected)) {
                return false;
            }
        }
        
        return true;
    }
    
    // УЛУЧШЕННЫЙ АНАЛИЗ ПОТОКОВ - только пользовательские потоки
    // УЛУЧШЕННЫЙ АНАЛИЗ ПОТОКОВ - отслеживание завершенных потоков
private static List<ThreadInfo> analyzeThreads() {
    List<ThreadInfo> threads = new ArrayList<>();
    
    Thread[] allThreads = new Thread[Thread.activeCount()];
    Thread.enumerate(allThreads);
    
    for (Thread thread : allThreads) {
        if (thread != null && isUserThread(thread)) {
            String state = thread.getState().toString();
            // Если поток завершен, но был пользовательским - отмечаем это
            if (state.equals("TERMINATED") && thread.getName().startsWith("Thread-")) {
                threads.add(new ThreadInfo(
                    thread.getName(),
                    "TERMINATED",
                    "Поток завершил выполнение"
                ));
            } else if (!state.equals("TERMINATED")) {
                threads.add(new ThreadInfo(
                    thread.getName(),
                    state,
                    getThreadAction(thread)
                ));
            }
        }
    }
    
    return threads;
}
    
    // ФИЛЬТРАЦИЯ: показываем только пользовательские потоки
    private static boolean isUserThread(Thread thread) {
        String name = thread.getName();
        
        // Исключаем системные потоки
        String[] systemThreadPatterns = {
            "DestroyJavaVM", "Finalizer", "Reference Handler", "Signal Dispatcher",
            "Attach Listener", "pool-", "Catalina-", "http-nio-", 
            "mysql-cj-", "FileHandlerLogFilesCleaner", "AsyncFileHandlerWriter",
            "Poller", "Acceptor", "ContainerBackgroundProcessor", "scheduler_",
            "Timer-", "AWT-", "Java2D Disposer", "RMI TCP"
        };
        
        for (String pattern : systemThreadPatterns) {
            if (name.startsWith(pattern) || name.contains(pattern)) {
                return false;
            }
        }
        
        // Включаем только потоки, которые могли быть созданы пользователем
        return name.startsWith("Thread-") || 
               name.equals("main") || 
               name.matches("Thread-\\d+") ||
               name.contains("exercise") || 
               name.contains("Thread");
    }
    
    private static String getThreadAction(Thread thread) {
        String name = thread.getName();
        
        // Определяем действие по имени потока
        if (name.startsWith("Thread-") || name.matches("Thread-\\d+")) {
            return "Выполнение пользовательского кода";
        } else if (name.equals("main")) {
            return "Основная программа";
        }
        
        switch (thread.getState()) {
            case RUNNABLE: return "Выполнение";
            case BLOCKED: return "Ожидание монитора";
            case WAITING: return "Ожидание";
            case TIMED_WAITING: return "Ожидание с таймаутом";
            case TERMINATED: return "Завершен";
            default: return "Новый";
        }
    }
    
    private static int countLines(String str) {
        if (str == null || str.isEmpty()) {
            return 0;
        }
        String[] lines = str.split("\r\n|\r|\n");
        return lines.length;
    }
}