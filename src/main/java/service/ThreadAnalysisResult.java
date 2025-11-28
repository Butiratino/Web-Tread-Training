package service;

public class ThreadAnalysisResult {
    private boolean hasThreadCreation = false;
    private boolean hasThreadStart = false;
    private boolean hasSynchronization = false;
    private boolean hasExecutors = false;
    private boolean hasRunnable = false;
    private boolean hasCallable = false;
    private int threadCount = 0;
    private String analysisDetails = "";
    
    public ThreadAnalysisResult() {}
    
    public ThreadAnalysisResult(boolean hasThreadCreation, boolean hasThreadStart, 
                               boolean hasSynchronization, int threadCount) {
        this.hasThreadCreation = hasThreadCreation;
        this.hasThreadStart = hasThreadStart;
        this.hasSynchronization = hasSynchronization;
        this.threadCount = threadCount;
    }
    
    public boolean isHasThreadCreation() { return hasThreadCreation; }
    public void setHasThreadCreation(boolean hasThreadCreation) { this.hasThreadCreation = hasThreadCreation; }
    
    public boolean isHasThreadStart() { return hasThreadStart; }
    public void setHasThreadStart(boolean hasThreadStart) { this.hasThreadStart = hasThreadStart; }
    
    public boolean isHasSynchronization() { return hasSynchronization; }
    public void setHasSynchronization(boolean hasSynchronization) { this.hasSynchronization = hasSynchronization; }
    
    public boolean isHasExecutors() { return hasExecutors; }
    public void setHasExecutors(boolean hasExecutors) { this.hasExecutors = hasExecutors; }
    
    public boolean isHasRunnable() { return hasRunnable; }
    public void setHasRunnable(boolean hasRunnable) { this.hasRunnable = hasRunnable; }
    
    public boolean isHasCallable() { return hasCallable; }
    public void setHasCallable(boolean hasCallable) { this.hasCallable = hasCallable; }
    
    public int getThreadCount() { return threadCount; }
    public void setThreadCount(int threadCount) { this.threadCount = threadCount; }
    public void incrementThreadCount() { this.threadCount++; }
    
    public String getAnalysisDetails() { return analysisDetails; }
    public void setAnalysisDetails(String analysisDetails) { this.analysisDetails = analysisDetails; }
    
    public void appendAnalysisDetail(String detail) { 
        this.analysisDetails += detail + "\n"; 
    }
    
    public boolean isValidThreadExercise() {
        return hasThreadCreation && hasThreadStart;
    }
    
    public boolean hasProperSynchronization() {
        return hasSynchronization;
    }
}