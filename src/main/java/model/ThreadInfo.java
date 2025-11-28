package model;

public class ThreadInfo {
    private String name;
    private String state; // NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED
    private String currentAction;

    public ThreadInfo() {}

    public ThreadInfo(String name, String state, String currentAction) {
        this.name = name;
        this.state = state;
        this.currentAction = currentAction;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getCurrentAction() { return currentAction; }
    public void setCurrentAction(String currentAction) { this.currentAction = currentAction; }
}