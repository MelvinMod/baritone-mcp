package baritonemcp;

import java.lang.reflect.Method;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class MainThread {
    private static volatile Object minecraft;
    private static volatile Method isSameThread;
    private static volatile Executor executor;

    private MainThread() {
    }

    public static Object minecraft() throws Exception {
        Object local = minecraft;
        if (local != null) {
            return local;
        }
        synchronized (MainThread.class) {
            local = minecraft;
            if (local != null) {
                return local;
            }
            Class<?> type = Class.forName("net.minecraft.client.Minecraft");
            Method getInstance = type.getMethod("getInstance");
            local = getInstance.invoke(null);
            if (local == null) {
                throw new IllegalStateException("Minecraft client is not available");
            }
            isSameThread = type.getMethod("isSameThread");
            executor = (Executor) local;
            minecraft = local;
            return local;
        }
    }

    public static boolean isOnMainThread() {
        try {
            Object local = minecraft();
            return (Boolean) isSameThread.invoke(local);
        } catch (Throwable throwable) {
            return false;
        }
    }

    public static <T> T call(Callable<T> task, long timeoutMillis) throws Exception {
        Object local = minecraft();
        if ((Boolean) isSameThread.invoke(local)) {
            return task.call();
        }
        CompletableFuture<T> future = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(task.call());
            } catch (Throwable throwable) {
                future.completeExceptionally(throwable);
            }
        });
        try {
            return future.get(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (TimeoutException exception) {
            throw new IllegalStateException("Timed out waiting for the Minecraft main thread", exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof Exception checked) {
                throw checked;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException(cause);
        }
    }
}
