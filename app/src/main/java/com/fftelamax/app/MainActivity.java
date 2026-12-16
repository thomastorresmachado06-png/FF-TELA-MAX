package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int CODIGO_AUTORIZACAO = 100;

    private TextView status;
    private EditText largura, altura;
    private SharedPreferences preferencias;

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

        preferencias = getSharedPreferences(
                "FF_TELA_MAX", MODE_PRIVATE);

        Shizuku.addRequestPermissionResultListener(
                resultadoPermissao);

        android.util.DisplayMetrics metrics =
                new android.util.DisplayMetrics();

        getWindowManager().getDefaultDisplay()
                .getRealMetrics(metrics);

        int w = metrics.widthPixels;
        int h = metrics.heightPixels;

        if (!preferencias.contains("largura_original")) {
            preferencias.edit()
                    .putInt("largura_original", w)
                    .putInt("altura_original", h)
                    .apply();
        }

        int originalW = preferencias.getInt(
                "largura_original", w);
        int originalH = preferencias.getInt(
                "altura_original", h);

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
        status.setTextColor(Color.WHITE);
        status.setTextSize(16);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 20, 0, 20);
        status.setText("Original salva: " +
                originalW + " x " + originalH);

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
            if (!Shizuku.pingBinder()) {
                status.setText("Shizuku não está em execução.");
            } else if (Shizuku.checkSelfPermission()
                    == PackageManager.PERMISSION_GRANTED) {
                status.setText("Shizuku autorizado!");
            } else {
                Shizuku.requestPermission(
                        CODIGO_AUTORIZACAO);
            }
        });

        Button consultar = new Button(this);
        consultar.setText("CONSULTAR RESOLUÇÃO");

        consultar.setOnClickListener(v -> {
            android.util.DisplayMetrics atual =
                    new android.util.DisplayMetrics();

            getWindowManager().getDefaultDisplay()
                    .getRealMetrics(atual);

            status.setText("Atual: " +
                    atual.widthPixels + " x " +
                    atual.heightPixels +
                    "\nOriginal salva: " +
                    originalW + " x " + originalH);
        });

        Button aplicar = new Button(this);
        aplicar.setText("APLICAR");
        aplicar.setEnabled(false);

        Button restaurar = new Button(this);
        restaurar.setText("RESTAURAR ORIGINAL");
        restaurar.setEnabled(false);

        TextView aviso = new TextView(this);
        aviso.setTextColor(Color.LTGRAY);
        aviso.setTextSize(12);
        aviso.setGravity(Gravity.CENTER);
        aviso.setText("Alterações de resolução ainda não estão ativadas.");

        layout.addView(titulo);
        layout.addView(status);
        layout.addView(largura);
        layout.addView(altura);
        layout.addView(verificar);
        layout.addView(consultar);
        layout.addView(aplicar);
        layout.addView(restaurar);
        layout.addView(aviso);

        setContentView(layout);
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(
                resultadoPermissao);
        super.onDestroy();
    }
    }
