package com.fftelamax.app;

import android.content.Context;
import android.os.IBinder;

public class ResolutionService extends ICommandService.Stub {

    private boolean executar(String comando) {
        try {
            Process processo = new ProcessBuilder(
                    "sh", "-c", comando
            ).start();

            return processo.waitFor() == 0;

        } catch (Exception e) {
            return false;
        }
    }

    public IBinder onBind() {
        return this;
    }

    @Override
    public int getStatus() {
        return executar("wm size") ? 1 : 0;
    }

    @Override
    public boolean applyResolution(int width, int height) {
        if (width < 320 || width > 3000 ||
            height < 480 || height > 5000) {
            return false;
        }

        return executar("wm size " + width + "x" + height);
    }

    @Override
    public boolean restoreResolution() {
        return executar("wm size reset");
    }
}
