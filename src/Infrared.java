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
import java.util.function.Consumer;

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

    static void send(Context context, Key key, Consumer<String> done) {
        Context app = context.getApplicationContext();
        try {
            worker.execute(() -> {
                String error = transmit(app, key);
                main.post(() -> done.accept(error));
            });
        } catch (RejectedExecutionException busy) {
            done.accept("请稍后再按");
        }
    }

    private static String transmit(Context app, Key key) {
        ConsumerIrManager manager = emitter(app);
        if (manager == null) return "未检测到红外发射器";
        try {
            long delay = nextAllowed - SystemClock.elapsedRealtime();
            if (delay > 0) SystemClock.sleep(delay);
            nextAllowed = SystemClock.elapsedRealtime() + 115;
            manager.transmit(Key.CARRIER_HZ, key.pattern());
            return null;
        } catch (RuntimeException failure) {
            return "红外发送失败";
        }
    }
}
