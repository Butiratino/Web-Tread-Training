package model;

public class CodeExecutionRequest {
    private String code;
    private int exerciseId;

    public CodeExecutionRequest() {}

    public CodeExecutionRequest(String code, int exerciseId) {
        this.code = code;
        this.exerciseId = exerciseId;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public int getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(int exerciseId) {
        this.exerciseId = exerciseId;
    }
}