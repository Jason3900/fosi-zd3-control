package io.jason.zd3remote;

import android.content.Context;
import android.hardware.ConsumerIrManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.IntConsumer;

final class Infrared {
    private static final Handler main = new Handler(Looper.getMainLooper());
    // One transmission at a time, with room for one more tap during the inter-frame gap.
    private static final ThreadPoolExecutor worker = new ThreadPoolExecutor(
            1, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1));
    static {
        worker.allowCoreThreadTimeOut(true);
    }
    private static long nextAllowed;

    static ConsumerIrManager emitter(Context context) {
        try {
            ConsumerIrManager manager = context.getSystemService(ConsumerIrManager.class);
            return manager != null && manager.hasIrEmitter() ? manager : null;
        } catch (RuntimeException unavailable) {
            return null;
        }
    }

    static void send(Context context, Key key, IntConsumer done) {
        Context app = context.getApplicationContext();
        try {
            worker.execute(() -> {
                int error = transmit(app, key);
                main.post(() -> done.accept(error));
            });
        } catch (RejectedExecutionException busy) {
            done.accept(R.string.busy);
        }
    }

    private static int transmit(Context app, Key key) {
        ConsumerIrManager manager = emitter(app);
        if (manager == null) return R.string.no_ir;
        try {
            long delay = nextAllowed - SystemClock.elapsedRealtime();
            if (delay > 0) SystemClock.sleep(delay);
            nextAllowed = SystemClock.elapsedRealtime() + 115;
            manager.transmit(Key.CARRIER_HZ, key.pattern());
            return 0;
        } catch (RuntimeException failure) {
            return R.string.ir_failed;
        }
    }
}
