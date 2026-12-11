package net.md_5.bungee.api.event;
public class ChatEvent {
    private Object sender;
    private String message;
    private boolean command;
    private boolean cancelled;
    public ChatEvent(Object sender, String message, boolean command) {
        this.sender = sender; this.message = message; this.command = command;
    }
    public Object getSender() { return sender; }
    public String getMessage() { return message; }
    public void setMessage(String m) { this.message = m; }
    public boolean isCommand() { return command; }
    public boolean isCancelled() { return cancelled; }
    public void setCancelled(boolean c) { this.cancelled = c; }
}
