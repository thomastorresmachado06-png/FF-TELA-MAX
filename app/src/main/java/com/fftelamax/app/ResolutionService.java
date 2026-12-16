package com.fftelamax.app;

import android.os.RemoteException;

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

    @Override
    public int getStatus() throws RemoteException {
        return executar("wm size") ? 1 : 0;
    }

    @Override
    public boolean applyResolution(int width, int height)
            throws RemoteException {

        if (width < 320 || width > 3000 ||
            height < 480 || height > 5000) {
            return false;
        }

        return executar("wm size " + width + "x" + height);
    }

    @Override
    public boolean restoreResolution() throws RemoteException {
        return executar("wm size reset");
    }
}
