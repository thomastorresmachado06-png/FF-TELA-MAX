package com.fftelamax.app;

import android.content.Context;
import android.os.RemoteException;
import android.util.Log;

import java.io.BufferedReader;
import java.io.InputStreamReader;

public class ResolutionService extends ICommandService.Stub {

    private static final String TAG = "FF_TELA_MAX";

    public ResolutionService(Context context) {
        Log.i(TAG, "Serviço iniciado com Context.");
    }

    private String executar(String comando) {
        Process processo = null;

        try {
            processo = new ProcessBuilder(
                    "sh", "-c", comando
            ).redirectErrorStream(true).start();

            BufferedReader leitor = new BufferedReader(
                    new InputStreamReader(
                            processo.getInputStream()
                    )
            );

            while (leitor.readLine() != null) {
                // Consome a saída do comando.
            }

            return processo.waitFor() == 0
                    ? "OK" : "ERRO";

        } catch (Exception e) {
            Log.e(TAG, "Falha no comando", e);
            return "ERRO";
        }
    }

    @Override
    public int getStatus() {
        return executar("wm size").equals("OK") ? 1 : 0;
    }

    @Override
    public boolean applyResolution(int width, int height) {
        if (width < 320 || width > 3000 ||
                height < 480 || height > 5000) {
            return false;
        }

        return executar(
                "wm size " + width + "x" + height
        ).equals("OK");
    }

    @Override
    public boolean restoreResolution(int width, int height) {
        if (width < 320 || width > 3000 ||
                height < 480 || height > 5000) {
            return false;
        }

        return executar(
                "wm size " + width + "x" + height
        ).equals("OK");
    }
}
