
package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    private static final int CODIGO_AUTORIZACAO = 100;
    private TextView status;
    private EditText largura, altura;

    private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener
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

        rikka.shizuku.Shizuku.addRequestPermissionResultListener(
                resultadoPermissao);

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
        status.setText("Resolução atual: 1080 x 2400");
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 25, 0, 25);

        largura = new EditText(this);
        largura.setHint("LARGURA");
        largura.setInputType(2);
        largura.setTextColor(Color.WHITE);
        largura.setHintTextColor(Color.GRAY);

        altura = new EditText(this);
        altura.setHint("ALTURA");
        altura.setInputType(2);
        altura.setTextColor(Color.WHITE);
        altura.setHintTextColor(Color.GRAY);

        Button verificar = new Button(this);
        verificar.setText("VERIFICAR SHIZUKU");

        verificar.setOnClickListener(v -> {
            if (!rikka.shizuku.Shizuku.pingBinder()) {
                status.setText("Shizuku não está em execução.");
            } else if (rikka.shizuku.Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                rikka.shizuku.Shizuku.requestPermission(
                        CODIGO_AUTORIZACAO);
            }
        });

        Button consultar = new Button(this);
        consultar.setText("CONSULTAR RESOLUÇÃO");

        consultar.setOnClickListener(v -> {
            android.util.DisplayMetrics metrics =
                    new android.util.DisplayMetrics();

            getWindowManager().getDefaultDisplay()
                    .getRealMetrics(metrics);

            status.setText("Resolução atual: "
                    + metrics.widthPixels + " x "
                    + metrics.heightPixels);
        });

        Button aplicar = new Button(this);
        aplicar.setText("APLICAR");
        aplicar.setEnabled(false);

        Button restaurar = new Button(this);
        restaurar.setText("RESTAURAR ORIGINAL");
        restaurar.setEnabled(false);

        layout.addView(titulo);
        layout.addView(status);
        layout.addView(largura);
        layout.addView(altura);
        layout.addView(verificar);
        layout.addView(consultar);
        layout.addView(aplicar);
        layout.addView(restaurar);

        setContentView(layout);
    }

    @Override
    protected void onDestroy() {
        rikka.shizuku.Shizuku.removeRequestPermissionResultListener(
                resultadoPermissao);
        super.onDestroy();
    }
            }
