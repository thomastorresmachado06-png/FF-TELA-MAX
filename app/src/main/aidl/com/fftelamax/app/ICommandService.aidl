
package com.fftelamax.app;

interface ICommandService {
    int getStatus();
    boolean applyResolution(int width, int height);
    boolean restoreResolution(int width, int height);
}
