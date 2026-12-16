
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
            status.setText(resultado == PackageManager.PERMISSION_GRANTED
                    ? "Shizuku autorizado!"
                    : "Autorização não concedida.");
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

        status = new TextView(this);
        status.setText("Verifique o Shizuku.");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 30);

        Button verificar = new Button(this);
        verificar.setText("VERIFICAR SHIZUKU");

        verificar.setOnClickListener(v -> {
            if (!Shizuku.pingBinder()) {
                status.setText("Shizuku não está em execução.");
            } else if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                status.setText("Solicitando autorização...");
                Shizuku.requestPermission(CODIGO_AUTORIZACAO);
            }
        });

        Button consultar = new Button(this);
        consultar.setText("CONSULTAR RESOLUÇÃO");

        consultar.setOnClickListener(v -> {
            if (!Shizuku.pingBinder()
                    || Shizuku.checkSelfPermission()
                    != PackageManager.PERMISSION_GRANTED) {
                status.setText("Autorize o Shizuku primeiro.");
                return;
            }

            android.util.DisplayMetrics metrics =
                    new android.util.DisplayMetrics();

            getWindowManager().getDefaultDisplay()
                    .getRealMetrics(metrics);

            status.setText("Resolução atual: "
                    + metrics.widthPixels + " x "
                    + metrics.heightPixels
                    + "\nNenhuma configuração foi alterada.");
        });

        layout.addView(titulo);
        layout.addView(status);
        layout.addView(verificar);
        layout.addView(consultar);

        setContentView(layout);
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(resultadoPermissao);
        super.onDestroy();
    }
}
