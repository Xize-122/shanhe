package io.github.xize122.shanhe.rules.profession;

public final class PuppetWorkbenchRule {
    public enum WorkStatus {
        EXECUTED,
        HALTED_UNLOADED,
        HALTED_UNAUTHORIZED,
        HALTED_OBSTACLE,
        HALTED_NO_TOOL_DURABILITY
    }

    private int toolDurability;
    private int completedOps = 0;
    private boolean halted = false;
    private WorkStatus lastStatus = WorkStatus.EXECUTED;

    public PuppetWorkbenchRule(int initialToolDurability) {
        this.toolDurability = Math.max(0, initialToolDurability);
    }

    public int toolDurability() { return toolDurability; }
    public int completedOps() { return completedOps; }
    public boolean isHalted() { return halted; }
    public WorkStatus lastStatus() { return lastStatus; }

    public void setToolDurability(int durability) {
        this.toolDurability = Math.max(0, durability);
        if (this.toolDurability > 0) {
            this.halted = false;
        }
    }

    public WorkStatus stepWork(boolean chunkLoaded, boolean authorized, boolean pathClear) {
        if (!chunkLoaded) {
            halted = true;
            lastStatus = WorkStatus.HALTED_UNLOADED;
            return lastStatus;
        }
        if (!authorized) {
            halted = true;
            lastStatus = WorkStatus.HALTED_UNAUTHORIZED;
            return lastStatus;
        }
        if (!pathClear) {
            halted = true;
            lastStatus = WorkStatus.HALTED_OBSTACLE;
            return lastStatus;
        }
        if (toolDurability <= 0) {
            halted = true;
            lastStatus = WorkStatus.HALTED_NO_TOOL_DURABILITY;
            return lastStatus;
        }
        halted = false;
        toolDurability--;
        completedOps++;
        lastStatus = WorkStatus.EXECUTED;
        return lastStatus;
    }

    public void load(int toolDurability, int completedOps, boolean halted) {
        this.toolDurability = Math.max(0, toolDurability);
        this.completedOps = Math.max(0, completedOps);
        this.halted = halted;
    }
}
