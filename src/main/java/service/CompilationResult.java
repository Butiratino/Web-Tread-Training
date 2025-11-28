package service;

import model.ThreadInfo;
import java.util.List;

public class CompilationResult {
    private boolean success;
    private String output;
    private String error;
    private List<ThreadInfo> threads;
    private boolean passed;
    
    public CompilationResult(boolean success, String output, String error, List<ThreadInfo> threads) {
        this(success, output, error, threads, false);
    }
    
    public CompilationResult(boolean success, String output, String error, List<ThreadInfo> threads, boolean passed) {
        this.success = success;
        this.output = output;
        this.error = error;
        this.threads = threads;
        this.passed = passed;
    }
    
    public boolean isSuccess() { return success; }
    public String getOutput() { return output; }
    public String getError() { return error; }
    public List<ThreadInfo> getThreads() { return threads; }
    public boolean isPassed() { return passed; }
}