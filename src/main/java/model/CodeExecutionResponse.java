package model;

import java.util.List;

public class CodeExecutionResponse {
    private boolean success;
    private String output;
    private String error;
    private boolean passed;
    private List<ThreadInfo> threads;

    public CodeExecutionResponse() {}

    public CodeExecutionResponse(boolean success, String output, String error, boolean passed, List<ThreadInfo> threads) {
        this.success = success;
        this.output = output;
        this.error = error;
        this.passed = passed;
        this.threads = threads;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getOutput() { return output; }
    public void setOutput(String output) { this.output = output; }

    public String getError() { return error; }
    public void setError(String error) { this.error = error; }

    public boolean isPassed() { return passed; }
    public void setPassed(boolean passed) { this.passed = passed; }

    public List<ThreadInfo> getThreads() { return threads; }
    public void setThreads(List<ThreadInfo> threads) { this.threads = threads; }
}