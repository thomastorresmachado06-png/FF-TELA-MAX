package com.fftelamax.app;

import android.content.Context;
import android.os.IBinder;
import android.util.Log;

public class ResolutionService extends ICommandService.Stub {

    private static final String TAG = "FF_TELA_MAX";

    public ResolutionService() {
        Log.i(TAG, "Serviço iniciado pelo Shizuku.");
    }

    public ResolutionService(Context context) {
        Log.i(TAG, "Serviço iniciado com Context.");
    }

    private boolean executar(String comando) {
        try {
            Process processo = new ProcessBuilder(
                    "sh", "-c", comando
            ).start();

            return processo.waitFor() == 0;

        } catch (Exception e) {
            Log.e(TAG, "Erro ao executar comando", e);
            return false;
        }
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

