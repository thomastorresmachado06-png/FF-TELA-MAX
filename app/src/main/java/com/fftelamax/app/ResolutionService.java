package com.fftelamax.app;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;
import androidx.annotation.Keep;

import java.io.BufferedReader;
import java.io.InputStreamReader;

@Keep
public class ResolutionService extends ICommandService.Stub {

    private static final String TAG = "FF_TELA_MAX";

    @Keep
    public ResolutionService(Context context) {
        Log.i(TAG, "Serviço iniciado pelo Shizuku.");
    }

    @Keep
    public ResolutionService() {
        Log.i(TAG, "Serviço iniciado sem Context.");
    }

    private boolean executar(String comando) {
        Process processo = null;

        try {
            processo = new ProcessBuilder("sh", "-c", comando)
                    .redirectErrorStream(true)
                    .start();

            BufferedReader leitor = new BufferedReader(
                    new InputStreamReader(processo.getInputStream()));

            while (leitor.readLine() != null) {
                // Consome a saída.
            }

            return processo.waitFor() == 0;

        } catch (Exception e) {
            Log.e(TAG, "Erro ao executar comando", e);
            return false;
        } finally {
            if (processo != null) {
                processo.destroy();
            }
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
    public boolean restoreResolution(int width, int height) {
        if (width < 320 || width > 3000 ||
                height < 480 || height > 5000) {
            return false;
        }

        return executar("wm size " + width + "x" + height);
    }
}
