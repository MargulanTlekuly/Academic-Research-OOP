package util;

import interfaces.MenuCommand;

public class MenuActionCommand implements MenuCommand {
    private String commandName;
    private Runnable action;

    public MenuActionCommand(String commandName, Runnable action) {
        this.commandName = commandName;
        this.action = action;
    }

    @Override
    public void execute() {
        action.run();
    }

    @Override
    public String getCommandName() {
        return commandName;
    }
}
