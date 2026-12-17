
package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.os.Handler;
import android.os.Looper;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int CODIGO_AUTORIZACAO = 100;
    private static final String PREFS = "FF_TELA_MAX";

    private TextView status;
    private EditText largura, altura;
    private SharedPreferences preferencias;

    private ICommandService servico;
    private boolean conectando = false;
    private String acaoPendente = "consultar";

    private int larguraOriginal;
    private int alturaOriginal;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable timeout = () -> {
        if (conectando && servico == null) {
            conectando = false;
            status.setText(
                "Tempo esgotado ao iniciar o serviço. " +
                "Verifique o Shizuku."
            );
        }
    };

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

    private final ServiceConnection conexao =
            new ServiceConnection() {

        @Override
        public void onServiceConnected(
                ComponentName nome, IBinder binder) {

            servico = ICommandService.Stub.asInterface(binder);
            conectando = false;
            handler.removeCallbacks(timeout);

            status.setText("Serviço conectado!");
            executarAcao();
        }

        @Override
        public void onServiceDisconnected(ComponentName nome) {
            servico = null;
            conectando = false;
            handler.removeCallbacks(timeout);
            status.setText("Serviço desconectado.");
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        preferencias = getSharedPreferences(PREFS, MODE_PRIVATE);

        android.util.DisplayMetrics metrics =
                new android.util.DisplayMetrics();

        getWindowManager().getDefaultDisplay()
                .getRealMetrics(metrics);

        larguraOriginal = preferencias.getInt(
                "largura_original", metrics.widthPixels);

        alturaOriginal = preferencias.getInt(
                "altura_original", metrics.heightPixels);

        if (!preferencias.contains("largura_original")) {
            preferencias.edit()
                    .putInt("largura_original", larguraOriginal)
                    .putInt("altura_original", alturaOriginal)
                    .apply();
        }

        Shizuku.addRequestPermissionResultListener(
                resultadoPermissao);

        Shizuku.UserServiceArgs argumentos =
                new Shizuku.UserServiceArgs(
                    new ComponentName(
                        getPackageName(),
                        ResolutionService.class.getName()
                    ))
                    .processNameSuffix("fftelamax")
                    .daemon(false)
                    .tag("FF_TELA_MAX_SERVICE")
                    .version(4);

        criarInterface();
    }

    private void criarInterface() {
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
                larguraOriginal + " x " + alturaOriginal);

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
        verificar.setOnClickListener(v -> verificarShizuku());

        Button consultar = new Button(this);
        consultar.setText("CONSULTAR RESOLUÇÃO");
        consultar.setOnClickListener(v -> iniciarServico("consultar"));

        Button aplicar = new Button(this);
        aplicar.setText("APLICAR");
        aplicar.setOnClickListener(v -> iniciarServico("aplicar"));

        Button restaurar = new Button(this);
        restaurar.setText("RESTAURAR ORIGINAL");
        restaurar.setOnClickListener(v -> iniciarServico("restaurar"));

        TextView aviso = new TextView(this);
        aviso.setTextColor(Color.LTGRAY);
        aviso.setTextSize(12);
        aviso.setGravity(Gravity.CENTER);
        aviso.setText(
            "A resolução altera a tela inteira do Android."
        );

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

    private void verificarShizuku() {
        if (!Shizuku.pingBinder()) {
            status.setText("Shizuku não está em execução.");
            return;
        }

        if (Shizuku.checkSelfPermission()
                == PackageManager.PERMISSION_GRANTED) {
            status.setText("Shizuku autorizado!");
        } else {
            Shizuku.requestPermission(CODIGO_AUTORIZACAO);
        }
    }

    private void iniciarServico(String acao) {
        acaoPendente = acao;

        if (!Shizuku.pingBinder()) {
            status.setText("Inicie o Shizuku primeiro.");
            return;
        }

        if (Shizuku.checkSelfPermission()
                != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(CODIGO_AUTORIZACAO);
            return;
        }

        if (servico != null) {
            executarAcao();
            return;
        }

        if (conectando) {
            status.setText("Aguardando conexão com o serviço...");
            return;
        }

        try {
            status.setText("Solicitando conexão ao Shizuku...");
            conectando = true;

            Shizuku.UserServiceArgs argumentos =
                    new Shizuku.UserServiceArgs(
                        new ComponentName(
                            getPackageName(),
                            ResolutionService.class.getName()
                        ))
                        .processNameSuffix("fftelamax")
                        .daemon(false)
                        .tag("FF_TELA_MAX_SERVICE")
                        .version(4);

            Shizuku.bindUserService(argumentos, conexao);

            handler.removeCallbacks(timeout);
            handler.postDelayed(timeout, 15000);

        } catch (Exception e) {
            conectando = false;
            status.setText(
                "Erro ao conectar: " + e.getMessage()
            );
        }
    }

    private void executarAcao() {
        if (servico == null) return;

        try {
            if ("aplicar".equals(acaoPendente)) {
                int w = Integer.parseInt(
                    largura.getText().toString().trim());

                int h = Integer.parseInt(
                    altura.getText().toString().trim());

                boolean ok = servico.applyResolution(w, h);

                status.setText(ok
                    ? "Resolução aplicada."
                    : "Não foi possível aplicar.");

            } else if ("restaurar".equals(acaoPendente)) {

                boolean ok = servico.restoreResolution(
                    larguraOriginal, alturaOriginal);

                status.setText(ok
                    ? "Resolução original restaurada."
                    : "Não foi possível restaurar.");

            } else {
                int resultado = servico.getStatus();

                android.util.DisplayMetrics atual =
                        new android.util.DisplayMetrics();

                getWindowManager().getDefaultDisplay()
                        .getRealMetrics(atual);

                status.setText(
                    "Serviço: " +
                    (resultado == 1 ? "conectado" : "erro") +
                    "\nAtual: " + atual.widthPixels +
                    " x " + atual.heightPixels
                );
            }

        } catch (NumberFormatException e) {
            status.setText("Digite largura e altura válidas.");

        } catch (RemoteException e) {
            status.setText("Erro de comunicação com o serviço.");
        }
    }

    @Override
    protected void onDestroy() {
        Shizuku.removeRequestPermissionResultListener(
                resultadoPermissao);

        handler.removeCallbacks(timeout);

        super.onDestroy();
    }
        }
