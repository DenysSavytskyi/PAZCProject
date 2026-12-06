package sk.upjs.ics.ui;

/** A controller that must clean up (stop timers, save state) when its window is left or closed. */
public interface Disposable {
    /** Called by SceneManager before another window is shown and when the application window is closed. Must be idempotent. */
    void onClose();
}
