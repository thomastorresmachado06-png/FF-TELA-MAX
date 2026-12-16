
package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int CODIGO_AUTORIZACAO = 100;
    private TextView status;

    private final Shizuku.OnRequestPermissionResultListener
            resultadoPermissao = (codigo, resultado) -> {
        if (codigo == CODIGO_AUTORIZACAO) {
            if (resultado == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                status.setText("Autorização não concedida.");
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Shizuku.addRequestPermissionResultListener(resultadoPermissao);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(15, 15, 15));

        TextView titulo = new TextView(this);
        titulo.setText("FF TELA MAX");
        titulo.setTextColor(Color.RED);
        titulo.setTextSize(30);
        titulo.setGravity(Gravity.CENTER);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("INTEGRAÇÃO COM SHIZUKU");
        subtitulo.setTextColor(Color.WHITE);
        subtitulo.setTextSize(17);
        subtitulo.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setText("Verifique a conexão com Shizuku.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 30);

        Button verificar = new Button(this);
        verificar.setText("VERIFICAR SHIZUKU");

        verificar.setOnClickListener(v -> {
            try {
                if (!Shizuku.pingBinder()) {
                    status.setText("Shizuku não está em execução.");
                    return;
                }

                if (Shizuku.checkSelfPermission()
                        == PackageManager.PERMISSION_GRANTED) {
                    status.setText("Shizuku autorizado!");
                } else if (Shizuku.isPreV11()) {
                    status.setText("Atualize o Shizuku.");
                } else {
                    status.setText("Solicitando autorização...");
                    Shizuku.requestPermission(CODIGO_AUTORIZACAO);
                }

            } catch (Exception e) {
                status.setText("Erro ao verificar Shizuku.");
            }
        });

        layout.addView(titulo);
        layout.addView(subtitulo);
        layout.addView(status);
        layout.addView(verificar);

        setContentView(layout);
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(resultadoPermissao);
        super.onDestroy();
    }
}
