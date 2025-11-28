package service;

import model.CodeExecutionRequest;
import model.CodeExecutionResponse;
import model.ThreadInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.regex.Matcher;

public class CodeExecutionService {
    
    public CodeExecutionResponse executeCode(CodeExecutionRequest request) {
        String code = request.getCode();
        int exerciseId = request.getExerciseId();
        
        try {
            if (!isCodeSafe(code)) {
                return new CodeExecutionResponse(false, "", "Код содержит опасные операции", false, new ArrayList<>());
            }
            
            if (exerciseId == 2) {
                return analyzeExercise2WithImprovedParser(code);
            }
            
            if (exerciseId == 1) {
                return executeExercise1WithEnhancedCheck(code);
            }
            
            CompilationResult result = JavaCodeCompiler.compileAndExecute(code, exerciseId);
            
            if (result.isSuccess()) {
                return new CodeExecutionResponse(true, result.getOutput(), "", result.isPassed(), result.getThreads());
            } else {
                return new CodeExecutionResponse(false, "", result.getError(), false, new ArrayList<>());
            }
            
        } catch (Exception e) {
            return new CodeExecutionResponse(false, "", "Системная ошибка: " + e.getMessage(), false, new ArrayList<>());
        }
    }
    
    private CodeExecutionResponse executeExercise1WithEnhancedCheck(String code) {
        try {
            Exercise1StructureAnalysis structureAnalysis = analyzeExercise1Structure(code);
            
            boolean structureValid = structureAnalysis.hasThreadCreation && 
                                   structureAnalysis.hasThreadStart && 
                                   structureAnalysis.hasThreadJoin && 
                                   structureAnalysis.hasPrintInThread;
            
            if (!structureValid) {
                return createExercise1StructureError(structureAnalysis);
            }
            
            CompilationResult result = JavaCodeCompiler.compileAndExecute(code, 1);
            
            if (result.isSuccess()) {
                boolean outputValid = validateExercise1Output(result.getOutput());
                List<ThreadInfo> threads = createEnhancedThreadInfo(result.getThreads(), structureAnalysis);
                boolean passed = structureValid && outputValid;
                String detailedOutput = createExercise1EnhancedOutput(result.getOutput(), structureAnalysis, passed, outputValid);
                
                return new CodeExecutionResponse(true, detailedOutput, "", passed, threads);
            } else {
                String errorMessage = result.getError();
                String userFriendlyError = transformCompilerError(errorMessage);
                return new CodeExecutionResponse(false, "", userFriendlyError, false, new ArrayList<>());
            }
            
        } catch (Exception e) {
            return new CodeExecutionResponse(false, "", "Ошибка выполнения: " + e.getMessage(), false, new ArrayList<>());
        }
    }
    
    private String transformCompilerError(String compilerError) {
        if (compilerError == null || compilerError.trim().isEmpty()) {
            return "Неизвестная ошибка компиляции";
        }
        
        if (compilerError.contains("cannot find symbol") && compilerError.contains("i")) {
            return "Ошибка: переменная 'i' не объявлена. Добавьте 'int' перед 'i = 1' в цикле for.";
        }
        
        if (compilerError.contains("expected")) {
            return "Ошибка синтаксиса: проверьте правильность расстановки скобок и точек с запятой";
        }
        
        if (compilerError.contains("missing return statement")) {
            return "Ошибка: в методе отсутствует return statement";
        }
        
        if (compilerError.contains("class, interface, or enum expected")) {
            return "Ошибка структуры класса: проверьте фигурные скобки и объявление класса";
        }
        
        if (compilerError.length() > 500) {
            String shortError = compilerError.substring(0, 500);
            int lastNewLine = shortError.lastIndexOf('\n');
            if (lastNewLine > 0) {
                shortError = shortError.substring(0, lastNewLine);
            }
            return "Ошибка компиляции: " + shortError + " (сообщение сокращено)";
        }
        
        return "Ошибка компиляции: " + compilerError;
    }
    
    private List<ThreadInfo> createEnhancedThreadInfo(List<ThreadInfo> actualThreads, Exercise1StructureAnalysis structure) {
        List<ThreadInfo> threads = new ArrayList<>();
        
        threads.add(new ThreadInfo("main", "RUNNABLE", "Основная программа"));
        
        if (structure.hasThreadCreation && structure.hasThreadStart) {
            boolean userThreadFound = false;
            
            if (actualThreads != null) {
                for (ThreadInfo thread : actualThreads) {
                    if (isUserThread(thread)) {
                        threads.add(thread);
                        userThreadFound = true;
                    }
                }
            }
            
            if (!userThreadFound) {
                threads.add(new ThreadInfo("Thread-1", "TERMINATED", "Пользовательский поток завершен"));
            }
        }
        
        return threads;
    }
    
    private Exercise1StructureAnalysis analyzeExercise1Structure(String code) {
        Exercise1StructureAnalysis analysis = new Exercise1StructureAnalysis();
        
        String normalizedCode = normalizeCode(code);
        analysis.hasThreadCreation = normalizedCode.contains("new Thread");
        analysis.hasThreadStart = countMethodCalls(normalizedCode, "start") > 0;
        analysis.hasThreadJoin = countMethodCalls(normalizedCode, "join") > 0;
        analysis.hasPrintInThread = hasPrintInsideThread(code);
        
        return analysis;
    }
    
    private String normalizeCode(String code) {
        String noSingleLineComments = code.replaceAll("//.*", "");
        String noMultiLineComments = noSingleLineComments.replaceAll("/\\*.*?\\*/", "");
        return noMultiLineComments.replaceAll("\\s+", " ");
    }
    
    private boolean hasPrintInsideThread(String code) {
        Pattern threadPattern = Pattern.compile(
            "new\\s+Thread\\s*\\(\\s*\\(\\s*\\)\\s*->\\s*\\{([^}]*)\\}",
            Pattern.DOTALL
        );
        
        Matcher matcher = threadPattern.matcher(code);
        while (matcher.find()) {
            String threadBody = matcher.group(1);
            if (threadBody.contains("System.out.println") && hasNumberLoop(threadBody)) {
                return true;
            }
        }
        
        Pattern runnablePattern = Pattern.compile(
            "new\\s+Thread\\s*\\(\\s*new\\s+Runnable\\s*\\(\\s*\\)\\s*\\{([^}]*)\\}",
            Pattern.DOTALL
        );
        
        matcher = runnablePattern.matcher(code);
        while (matcher.find()) {
            String threadBody = matcher.group(1);
            if (threadBody.contains("System.out.println") && hasNumberLoop(threadBody)) {
                return true;
            }
        }
        
        return false;
    }
    
    private boolean hasNumberLoop(String code) {
        return (code.contains("for (int i = 1") || code.contains("for (int i=1") || 
                code.contains("for(int i = 1") || code.contains("for(int i=1") ||
                code.contains("i <= 5") || code.contains("i<6") || code.contains("i < 6") ||
                code.contains("i = 1") || code.contains("i=1"));
    }
    
    private boolean validateExercise1Output(String output) {
        if (output == null || output.trim().isEmpty()) {
            return false;
        }
        
        String[] lines = output.split("\r\n|\r|\n");
        List<String> nonEmptyLines = new ArrayList<>();
        for (String line : lines) {
            String trimmed = line.trim();
            if (!trimmed.isEmpty()) {
                nonEmptyLines.add(trimmed);
            }
        }
        
        if (nonEmptyLines.size() != 5) {
            return false;
        }
        
        for (int i = 0; i < 5; i++) {
            String expected = String.valueOf(i + 1);
            if (!nonEmptyLines.get(i).equals(expected)) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean isUserThread(ThreadInfo thread) {
        if (thread == null) return false;
        String name = thread.getName();
        if (name == null) return false;
        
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
        
        return name.startsWith("Thread-") || 
               name.matches("Thread-\\d+") ||
               name.contains("exercise") || 
               name.contains("Thread");
    }
    
    private String createExercise1EnhancedOutput(String executionOutput, 
                                               Exercise1StructureAnalysis structure, 
                                               boolean passed, 
                                               boolean outputValid) {
        StringBuilder output = new StringBuilder();
        
        output.append("Анализ упражнения 1\n\n");
        
        output.append("Проверка структуры кода:\n");
        output.append("Создание потока: ").append(structure.hasThreadCreation ? "ДА" : "НЕТ").append("\n");
        output.append("Запуск потока: ").append(structure.hasThreadStart ? "ДА" : "НЕТ").append("\n");
        output.append("Ожидание завершения: ").append(structure.hasThreadJoin ? "ДА" : "НЕТ").append("\n");
        output.append("Вывод в потоке: ").append(structure.hasPrintInThread ? "ДА" : "НЕТ").append("\n");
        output.append("Корректный вывод: ").append(outputValid ? "ДА" : "НЕТ").append("\n");
        
        output.append("\nВывод программы:\n");
        if (executionOutput != null && !executionOutput.trim().isEmpty()) {
            output.append(executionOutput);
            
            String[] lines = executionOutput.split("\r\n|\r|\n");
            List<String> nonEmptyLines = new ArrayList<>();
            for (String line : lines) {
                String trimmed = line.trim();
                if (!trimmed.isEmpty()) {
                    nonEmptyLines.add(trimmed);
                }
            }
            output.append("\n\nАнализ вывода:\n");
            output.append("Строк вывода: ").append(nonEmptyLines.size()).append("\n");
            if (nonEmptyLines.size() == 5) {
                output.append("Содержит числа 1-5: ").append(outputValid ? "ДА" : "НЕТ").append("\n");
            } else {
                output.append("Содержит числа 1-5: НЕТ (найдено ").append(nonEmptyLines.size()).append(" строк)\n");
            }
        } else {
            output.append("(нет вывода)");
        }
        
        output.append("\nРезультат:\n");
        
        if (passed) {
            output.append("УПРАЖНЕНИЕ ВЫПОЛНЕНО УСПЕШНО\n");
            output.append("Все требования выполнены\n");
        } else {
            output.append("УПРАЖНЕНИЕ НЕ ВЫПОЛНЕНО\n");
            
            if (!structure.hasThreadCreation) {
                output.append("- Код не создает новый поток\n");
            }
            if (!structure.hasThreadStart) {
                output.append("- Поток не запущен\n");
            }
            if (!structure.hasThreadJoin) {
                output.append("- Поток не ожидается\n");
            }
            if (!structure.hasPrintInThread) {
                output.append("- Числа выводятся в основном потоке\n");
            }
            if (!outputValid) {
                output.append("- Вывод не соответствует требованиям\n");
            }
        }
        
        return output.toString();
    }
    
    private CodeExecutionResponse createExercise1StructureError(Exercise1StructureAnalysis analysis) {
        StringBuilder errorOutput = new StringBuilder();
        
        errorOutput.append("Анализ упражнения 1\n\n");
        errorOutput.append("Ошибка структуры кода\n\n");
        
        errorOutput.append("Проблемы:\n");
        if (!analysis.hasThreadCreation) {
            errorOutput.append("- Код не создает новый поток\n");
        }
        if (!analysis.hasThreadStart) {
            errorOutput.append("- Поток не запущен\n");
        }
        if (!analysis.hasThreadJoin) {
            errorOutput.append("- Поток не ожидается\n");
        }
        if (!analysis.hasPrintInThread) {
            errorOutput.append("- Числа выводятся в основном потоке\n");
        }
        
        errorOutput.append("\nПравильная структура:\n");
        errorOutput.append("public class SimpleThreadExercise {\n");
        errorOutput.append("    public static void main(String[] args) throws InterruptedException {\n");
        errorOutput.append("        Thread thread = new Thread(() -> {\n");
        errorOutput.append("            for (int i = 1; i <= 5; i++) {\n");
        errorOutput.append("                System.out.println(i);\n");
        errorOutput.append("        });\n");
        errorOutput.append("        thread.start();\n");
        errorOutput.append("        thread.join();\n");
        errorOutput.append("    }\n");
        errorOutput.append("}\n");
        
        return new CodeExecutionResponse(false, errorOutput.toString(), "Неправильная структура кода", false, new ArrayList<>());
    }
    
    private CodeExecutionResponse analyzeExercise2WithImprovedParser(String code) {
        try {
            List<ThreadInfo> threads = new ArrayList<>();
            StringBuilder output = new StringBuilder();
            
            output.append("Структурный анализ кода\n\n");
            
            ImprovedStructureAnalysis analysis = analyzeImprovedStructure(code);
            
            output.append("Результаты анализа:\n");
            output.append("1. Корректные потоки: ").append(analysis.validThreadsCount).append("/2\n");
            output.append("2. Потоки запущены: ").append(analysis.threadsStarted).append("/2\n");
            output.append("3. Ожидание завершения: ").append(analysis.joinOperations).append("/2\n");
            
            output.append("\nДетальный анализ структуры:\n");
            
            for (int i = 0; i < analysis.threadStructures.size(); i++) {
                ImprovedThreadStructure structure = analysis.threadStructures.get(i);
                output.append("Поток ").append(i + 1).append(": ");
                
                if (structure.isValid) {
                    output.append("Корректная структура\n");
                    output.append("   Циклы: ").append(structure.loopCount).append("\n");
                    output.append("   Синхронизация: внутри цикла\n");
                    output.append("   Увеличение счетчика: внутри synchronized\n");
                } else {
                    output.append("Проблемы со структурой:\n");
                    if (!structure.hasLoop) output.append("   Нет цикла\n");
                    if (!structure.hasSync) output.append("   Нет синхронизации\n");
                    if (!structure.hasIncrement) output.append("   Нет увеличения счетчика\n");
                    if (structure.hasLoop && structure.hasSync && !structure.syncInLoop) 
                        output.append("   Синхронизация не внутри цикла\n");
                    if (structure.hasSync && structure.hasIncrement && !structure.incrementInSync) 
                        output.append("   Увеличение счетчика не внутри synchronized\n");
                }
            }
            
            output.append("\nИтоговый результат:\n");
            
            threads.add(new ThreadInfo("main", "RUNNABLE", "Анализ структуры"));
            for (int i = 0; i < Math.min(analysis.threadStructures.size(), 2); i++) {
                String status = analysis.threadStructures.get(i).isValid ? "Корректная структура" : "Ошибка структуры";
                threads.add(new ThreadInfo("Thread-" + (i + 1), "RUNNABLE", status));
            }
            
            boolean passed = analysis.validThreadsCount >= 2 && 
                           analysis.threadsStarted >= 2 && 
                           analysis.joinOperations >= 2;
            
            if (passed) {
                output.append("Все требования выполнены\n");
                output.append("Структура кода корректна\n");
            } else {
                output.append("Структура кода некорректна\n");
                
                output.append("\nОсновные проблемы:\n");
                if (analysis.validThreadsCount < 2) {
                    output.append("- Недостаточно потоков с корректной структурой\n");
                }
                if (analysis.threadsStarted < 2) {
                    output.append("- Не все потоки запущены\n");
                }
                if (analysis.joinOperations < 2) {
                    output.append("- Не все потоки ожидаются\n");
                }
            }
            
            return new CodeExecutionResponse(true, output.toString(), "", passed, threads);
            
        } catch (Exception e) {
            return new CodeExecutionResponse(false, "", "Ошибка анализа: " + e.getMessage(), false, new ArrayList<>());
        }
    }
    
    private ImprovedStructureAnalysis analyzeImprovedStructure(String code) {
        ImprovedStructureAnalysis analysis = new ImprovedStructureAnalysis();
        
        String normalizedCode = normalizeCodeKeepingStructure(code);
        analyzeImprovedThreadStructures(normalizedCode, analysis);
        analysis.threadsStarted = countMethodCalls(normalizedCode, "start");
        analysis.joinOperations = countMethodCalls(normalizedCode, "join");
        
        return analysis;
    }
    
    private void analyzeImprovedThreadStructures(String code, ImprovedStructureAnalysis analysis) {
        Pattern threadPattern = Pattern.compile(
            "new\\s+Thread\\s*\\(\\s*\\(\\s*\\)\\s*->\\s*\\{([^}]+)\\}",
            Pattern.DOTALL
        );
        
        Matcher matcher = threadPattern.matcher(code);
        while (matcher.find()) {
            String threadBody = matcher.group(1).trim();
            ImprovedThreadStructure structure = analyzeImprovedThreadStructure(threadBody);
            analysis.threadStructures.add(structure);
            
            if (structure.isValid) {
                analysis.validThreadsCount++;
            }
        }
        
        if (analysis.threadStructures.isEmpty()) {
            Pattern runnablePattern = Pattern.compile(
                "new\\s+Thread\\s*\\(\\s*new\\s+Runnable\\s*\\(\\s*\\)\\s*\\{([^}]+)\\}",
                Pattern.DOTALL
            );
            
            matcher = runnablePattern.matcher(code);
            while (matcher.find()) {
                String threadBody = matcher.group(1).trim();
                ImprovedThreadStructure structure = analyzeImprovedThreadStructure(threadBody);
                analysis.threadStructures.add(structure);
                
                if (structure.isValid) {
                    analysis.validThreadsCount++;
                }
            }
        }
    }
    
    private ImprovedThreadStructure analyzeImprovedThreadStructure(String threadBody) {
        ImprovedThreadStructure structure = new ImprovedThreadStructure();
        
        String cleanBody = threadBody.replaceAll("\\s+", " ").trim();
        structure.hasLoop = hasLoop(cleanBody);
        structure.hasSync = hasSynchronization(cleanBody);
        structure.hasIncrement = hasCounterIncrement(cleanBody);
        
        if (structure.hasLoop && structure.hasSync && structure.hasIncrement) {
            boolean hasValidStructure = checkValidStructureCombination(cleanBody);
            
            if (hasValidStructure) {
                structure.syncInLoop = true;
                structure.incrementInSync = true;
                structure.isValid = true;
                structure.loopCount = countLoops(cleanBody);
            }
        }
        
        return structure;
    }
    
    private boolean checkValidStructureCombination(String code) {
        String simplified = code.toLowerCase();
        int loopIndex = Math.max(simplified.indexOf("for"), simplified.indexOf("while"));
        int syncIndex = simplified.indexOf("synchronized");
        int incrementIndex = findCounterIncrementIndex(simplified);
        
        boolean correctOrder = loopIndex != -1 && syncIndex != -1 && incrementIndex != -1 &&
                             loopIndex < syncIndex && syncIndex < incrementIndex;
        
        return correctOrder;
    }
    
    private int findCounterIncrementIndex(String code) {
        String[] incrementPatterns = {
            "counter++", "counter += 1", "counter = counter + 1",
            "count++", "count += 1", "count = count + 1"
        };
        
        for (String pattern : incrementPatterns) {
            int index = code.indexOf(pattern);
            if (index != -1) {
                return index;
            }
        }
        
        Pattern genericIncrement = Pattern.compile("\\b(?!i|j)(\\w+)\\+\\+");
        Matcher matcher = genericIncrement.matcher(code);
        if (matcher.find()) {
            return matcher.start();
        }
        
        return -1;
    }
    
    private int countLoops(String code) {
        int count = 0;
        count += countOccurrences(code, "for (");
        count += countOccurrences(code, "while (");
        count += countOccurrences(code, "for(");
        count += countOccurrences(code, "while(");
        return count;
    }
    
    private int countMethodCalls(String code, String methodName) {
        Pattern pattern = Pattern.compile("\\." + methodName + "\\s*\\(");
        Matcher matcher = pattern.matcher(code);
        int count = 0;
        while (matcher.find()) {
            count++;
        }
        return count;
    }
    
    private String normalizeCodeKeepingStructure(String code) {
        String noComments = code.replaceAll("//.*", "").replaceAll("/\\*.*?\\*/", "");
        return noComments.replaceAll("[ \\t]+", " ").trim();
    }
    
    private int countOccurrences(String text, String pattern) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(pattern, index)) != -1) {
            count++;
            index += pattern.length();
        }
        return count;
    }
    
    private boolean hasLoop(String code) {
        return code.contains("for (") || code.contains("while (") || 
               code.contains("for(") || code.contains("while(");
    }
    
    private boolean hasSynchronization(String code) {
        return code.contains("synchronized") || code.contains("Lock") || 
               code.contains("lock()");
    }
    
    private boolean hasCounterIncrement(String code) {
        return code.contains("counter++") || code.contains("counter += 1") || 
               code.contains("counter = counter + 1") || code.contains("count++") ||
               code.matches(".*\\b(?!i|j)(\\w+)\\+\\+.*");
    }
    
    private boolean isCodeSafe(String code) {
        String[] dangerousPatterns = {
            "Runtime.getRuntime()", "ProcessBuilder", "System.exit", 
            "FileWriter", "FileOutputStream", "Socket", "URLConnection",
            "Class.forName", "ClassLoader", "Reflection", "ThreadGroup",
            "setDaemon", "stop()", "destroy()", "unsafe", "Unsafe",
            "java.io.File", "java.net", "java.nio", "Process"
        };
        
        String lowerCode = code.toLowerCase();
        for (String pattern : dangerousPatterns) {
            if (lowerCode.contains(pattern.toLowerCase())) {
                return false;
            }
        }
        
        return true;
    }
    
    private static class Exercise1StructureAnalysis {
        boolean hasThreadCreation = false;
        boolean hasThreadStart = false;
        boolean hasThreadJoin = false;
        boolean hasPrintInThread = false;
    }
    
    private static class ImprovedStructureAnalysis {
        int validThreadsCount = 0;
        int threadsStarted = 0;
        int joinOperations = 0;
        List<ImprovedThreadStructure> threadStructures = new ArrayList<>();
    }
    
    private static class ImprovedThreadStructure {
        boolean hasLoop = false;
        boolean hasSync = false;
        boolean hasIncrement = false;
        boolean syncInLoop = false;
        boolean incrementInSync = false;
        boolean isValid = false;
        int loopCount = 0;
    }
}