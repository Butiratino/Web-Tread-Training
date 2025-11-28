package service;

import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class ThreadCodeAnalyzer {
    
    public static ThreadAnalysisResult analyzeCode(String code) {
        ThreadAnalysisResult result = new ThreadAnalysisResult();
        
        try {
            analyzeThreadCreationWithRegex(code, result);
            analyzeThreadStartWithRegex(code, result);
            analyzeSynchronizationWithRegex(code, result);
            analyzeExecutorsWithRegex(code, result);
            detailedAnalysisWithRegex(code, result);
            
        } catch (Exception e) {
            fallbackAnalysis(code, result);
            result.appendAnalysisDetail("Анализ с помощью регулярных выражений завершен с предупреждениями");
        }
        
        return result;
    }
    
    private static void analyzeThreadCreationWithRegex(String code, ThreadAnalysisResult result) {
        Pattern threadPattern = Pattern.compile("new\\s+Thread\\s*\\(");
        Matcher threadMatcher = threadPattern.matcher(code);
        if (threadMatcher.find()) {
            result.setHasThreadCreation(true);
            result.appendAnalysisDetail("Найдено создание Thread с помощью new Thread()");
        }
        
        Pattern runnablePattern = Pattern.compile("new\\s+Runnable\\s*\\(");
        Matcher runnableMatcher = runnablePattern.matcher(code);
        if (runnableMatcher.find()) {
            result.setHasRunnable(true);
            result.appendAnalysisDetail("Найдено создание Runnable");
        }
        
        Pattern callablePattern = Pattern.compile("new\\s+Callable\\s*\\(");
        Matcher callableMatcher = callablePattern.matcher(code);
        if (callableMatcher.find()) {
            result.setHasCallable(true);
            result.appendAnalysisDetail("Найдено создание Callable");
        }
        
        int threadCount = 0;
        threadMatcher = threadPattern.matcher(code);
        while (threadMatcher.find()) {
            threadCount++;
        }
        result.setThreadCount(threadCount);
    }
    
    private static void analyzeThreadStartWithRegex(String code, ThreadAnalysisResult result) {
        Pattern startPattern = Pattern.compile("\\.start\\s*\\(");
        Matcher startMatcher = startPattern.matcher(code);
        if (startMatcher.find()) {
            result.setHasThreadStart(true);
            result.appendAnalysisDetail("Найден запуск потока с помощью .start()");
        }
        
        Pattern executorPattern = Pattern.compile("\\.(execute|submit)\\s*\\(");
        Matcher executorMatcher = executorPattern.matcher(code);
        if (executorMatcher.find()) {
            result.setHasExecutors(true);
            result.appendAnalysisDetail("Найден вызов Executor: " + executorMatcher.group());
        }
    }
    
    private static void analyzeSynchronizationWithRegex(String code, ThreadAnalysisResult result) {
        Pattern syncPattern = Pattern.compile("synchronized\\s*\\(");
        Matcher syncMatcher = syncPattern.matcher(code);
        if (syncMatcher.find()) {
            result.setHasSynchronization(true);
            result.appendAnalysisDetail("Найдено ключевое слово synchronized");
        }
        
        Pattern lockPattern = Pattern.compile("\\bLock\\b|\\bReentrantLock\\b");
        Matcher lockMatcher = lockPattern.matcher(code);
        if (lockMatcher.find()) {
            result.setHasSynchronization(true);
            result.appendAnalysisDetail("Найдено использование Lock");
        }
        
        Pattern atomicPattern = Pattern.compile("\\bAtomic\\w+\\b|\\bvolatile\\b");
        Matcher atomicMatcher = atomicPattern.matcher(code);
        if (atomicMatcher.find()) {
            result.setHasSynchronization(true);
            result.appendAnalysisDetail("Найдено использование атомарных операций: " + atomicMatcher.group());
        }
    }
    
    private static void analyzeExecutorsWithRegex(String code, ThreadAnalysisResult result) {
        Pattern executorsPattern = Pattern.compile("\\bExecutors\\b|\\bExecutorService\\b");
        Matcher executorsMatcher = executorsPattern.matcher(code);
        if (executorsMatcher.find()) {
            result.setHasExecutors(true);
            result.appendAnalysisDetail("Найдено использование Executors");
        }
    }
    
    private static void detailedAnalysisWithRegex(String code, ThreadAnalysisResult result) {
        Pattern startPattern = Pattern.compile("\\.start\\s*\\(");
        Matcher startMatcher = startPattern.matcher(code);
        int startCount = 0;
        while (startMatcher.find()) {
            startCount++;
        }
        
        result.appendAnalysisDetail("Количество вызовов .start(): " + startCount);
        
        if (result.getThreadCount() > startCount) {
            result.appendAnalysisDetail("ВНИМАНИЕ: Создано потоков: " + result.getThreadCount() + 
                                      ", но запущено: " + startCount);
        }
    }
    
    private static void fallbackAnalysis(String code, ThreadAnalysisResult result) {
        String cleanCode = code.toLowerCase();
        
        if (cleanCode.contains("new thread") || cleanCode.contains("thread")) {
            result.setHasThreadCreation(true);
        }
        if (cleanCode.contains(".start()")) {
            result.setHasThreadStart(true);
        }
        if (cleanCode.contains("synchronized") || cleanCode.contains("lock") || 
            cleanCode.contains("atomic") || cleanCode.contains("volatile")) {
            result.setHasSynchronization(true);
        }
        if (cleanCode.contains("executors") || cleanCode.contains("executorservice")) {
            result.setHasExecutors(true);
        }
        if (cleanCode.contains("runnable")) {
            result.setHasRunnable(true);
        }
        if (cleanCode.contains("callable")) {
            result.setHasCallable(true);
        }
        
        int count = 0;
        String[] lines = code.split("\n");
        for (String line : lines) {
            if (line.contains("new Thread") || line.contains(".start()")) {
                count++;
            }
        }
        result.setThreadCount(count);
        
        result.appendAnalysisDetail("Использован упрощенный анализ по ключевым словам");
    }
}