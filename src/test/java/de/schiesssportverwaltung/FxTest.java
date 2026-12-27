package de.schiesssportverwaltung;

import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import javafx.application.Platform;

/** Starts JavaFX once on the headless platform and runs code on the application thread. */
final class FxTest {

	private static boolean started;

	private FxTest() {
	}

	// not a static initializer: the lambda runs on another thread and would wait for this class
	private static synchronized void start() {
		if (!started) {
			CompletableFuture<Void> running = new CompletableFuture<>();
			Platform.setImplicitExit(false);
			Platform.startup(() -> running.complete(null));
			running.orTimeout(30, TimeUnit.SECONDS).join();
			started = true;
		}
	}

	/** Returns after everything that was scheduled by the action has been processed as well. */
	static <T> T onFxThread(Callable<T> action) throws Exception {
		start();
		CompletableFuture<T> result = new CompletableFuture<>();
		Platform.runLater(() -> {
			try {
				result.complete(action.call());
			} catch (Throwable e) {
				result.completeExceptionally(e);
			}
		});
		T value = result.get(60, TimeUnit.SECONDS);
		for (int i = 0; i < 3; i++) {
			CompletableFuture<Void> flushed = new CompletableFuture<>();
			Platform.runLater(() -> flushed.complete(null));
			flushed.get(60, TimeUnit.SECONDS);
		}
		return value;
	}
}
