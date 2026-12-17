package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.content.ComponentName;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.util.DisplayMetrics;
import android.os.Handler;
import android.os.Looper;

import rikka.shizuku.Shizuku;

public class MainActivity extends Activity {

    private static final int CODIGO_AUTORIZACAO = 1001;

    private TextView status;
    private EditText campoLargura;
    private EditText campoAltura;

    private ICommandService servico;

    private boolean conectando = false;
    private boolean vinculacaoSolicitada = false;

    private int larguraOriginal;
    private int alturaOriginal;

    private String acaoPendente = "consultar";

    private SharedPreferences preferencias;

    private Shizuku.UserServiceArgs argumentos;

    private final Handler handler =
            new Handler(Looper.getMainLooper());

    private final Runnable tempoLimite = () -> {
        if (conectando && servico == null) {
            conectando = false;
            status.setText(
                    "Tempo esgotado. Verifique se o Shizuku está ativo."
            );

            if (vinculacaoSolicitada) {
                Shizuku.unbindUserService(
                        argumentos, conexao, true
                );
                vinculacaoSolicitada = false;
            }
        }
    };

    private final Shizuku.OnRequestPermissionResultListener
            listenerPermissao = (codigo, resultado) -> {

        if (codigo == CODIGO_AUTORIZACAO) {
            if (resultado == PackageManager.PERMISSION_GRANTED) {
                iniciarServico();
            } else {
                status.setText("Permissão do Shizuku não concedida.");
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
            vinculacaoSolicitada = true;

            handler.removeCallbacks(tempoLimite);

            status.setText("Serviço conectado!");

            executarAcao();
        }

        @Override
        public void onServiceDisconnected(ComponentName nome) {
            servico = null;
            conectando = false;
            vinculacaoSolicitada = false;

            handler.removeCallbacks(tempoLimite);

            status.setText("Conexão com o serviço perdida.");
        }
    };

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);

        preferencias = getSharedPreferences(
                "FF_TELA_MAX", MODE_PRIVATE
        );

        DisplayMetrics metricas = new DisplayMetrics();
        getWindowManager().getDefaultDisplay()
                .getRealMetrics(metricas);

        larguraOriginal = preferencias.getInt(
                "largura_original", metricas.widthPixels
        );

        alturaOriginal = preferencias.getInt(
                "altura_original", metricas.heightPixels
        );

        preferencias.edit()
                .putInt("largura_original", larguraOriginal)
                .putInt("altura_original", alturaOriginal)
                .apply();

        argumentos = new Shizuku.UserServiceArgs(
                new ComponentName(
                        getPackageName(),
                        ResolutionService.class.getName()
                )
        )
                .processNameSuffix("fftelamax")
                .daemon(false)
                .tag("FF_TELA_MAX_SERVICE")
                .version(5);

        Shizuku.addRequestPermissionResultListener(
                listenerPermissao
        );

        criarInterface();
    }

    private void criarInterface() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 35, 35, 35);
        layout.setBackgroundColor(Color.rgb(18, 18, 18));

        TextView titulo = new TextView(this);
        titulo.setText("FF TELA MAX");
        titulo.setTextColor(Color.WHITE);
        titulo.setTextSize(27);
        titulo.setGravity(Gravity.CENTER);
        layout.addView(titulo);

        status = new TextView(this);
        status.setText("Original salva: "
                + larguraOriginal + " x " + alturaOriginal);
        status.setTextColor(Color.GREEN);
        status.setTextSize(15);
        status.setPadding(0, 30, 0, 25);
        layout.addView(status);

        campoLargura = new EditText(this);
        campoLargura.setSingleLine(true);
        campoLargura.setHint("Largura");
        campoLargura.setInputType(2);
        campoLargura.setTextColor(Color.WHITE);
        campoLargura.setHintTextColor(Color.GRAY);
        campoLargura.setText("720");
        layout.addView(campoLargura);

        campoAltura = new EditText(this);
        campoAltura.setSingleLine(true);
        campoAltura.setHint("Altura");
        campoAltura.setInputType(2);
        campoAltura.setTextColor(Color.WHITE);
        campoAltura.setHintTextColor(Color.GRAY);
        campoAltura.setText("1600");
        layout.addView(campoAltura);

        adicionarBotao(layout, "VERIFICAR SHIZUKU", () -> {
            if (Shizuku.pingBinder()) {
                status.setText("Shizuku está em execução.");
            } else {
                status.setText("Shizuku não está em execução.");
            }
        });

        adicionarBotao(layout, "CONSULTAR RESOLUÇÃO", () -> {
            acaoPendente = "consultar";
            iniciarServico();
        });

        adicionarBotao(layout, "APLICAR", () -> {
            acaoPendente = "aplicar";
            iniciarServico();
        });

        adicionarBotao(layout, "RESTAURAR ORIGINAL", () -> {
            acaoPendente = "restaurar";
            iniciarServico();
        });

        ScrollView rolagem = new ScrollView(this);
        rolagem.addView(layout);

        setContentView(rolagem);
    }

    private void adicionarBotao(
            LinearLayout layout,
            String texto,
            Runnable acao) {

        Button botao = new Button(this);
        botao.setText(texto);

        botao.setOnClickListener(v -> acao.run());

        LinearLayout.LayoutParams parametros =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        parametros.setMargins(0, 12, 0, 0);

        layout.addView(botao, parametros);
    }

    private void iniciarServico() {

        if (!Shizuku.pingBinder()) {
            status.setText("Shizuku não está em execução.");
            return;
        }

        if (Shizuku.checkSelfPermission()
                != PackageManager.PERMISSION_GRANTED) {

            status.setText("Solicitando autorização...");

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
            conectando = true;

            status.setText("Conectando ao serviço...");

            Shizuku.bindUserService(argumentos, conexao);

            vinculacaoSolicitada = true;

            handler.removeCallbacks(tempoLimite);
            handler.postDelayed(tempoLimite, 15000);

        } catch (Exception e) {
            conectando = false;
            status.setText("Erro ao iniciar serviço: "
                    + e.getMessage());
        }
    }

    private void executarAcao() {

        if (servico == null) {
            status.setText("Serviço ainda não conectado.");
            return;
        }

        try {
            if ("aplicar".equals(acaoPendente)) {

                int largura = Integer.parseInt(
                        campoLargura.getText().toString()
                );

                int altura = Integer.parseInt(
                        campoAltura.getText().toString()
                );

                if (largura < 320 || altura < 480) {
                    status.setText("Resolução inválida.");
                    return;
                }

                boolean sucesso =
                        servico.applyResolution(largura, altura);

                status.setText(sucesso
                        ? "Comando enviado. Confira a tela."
                        : "Não foi possível aplicar.");

            } else if ("restaurar".equals(acaoPendente)) {

                boolean sucesso = servico.restoreResolution(
                        larguraOriginal, alturaOriginal
                );

                status.setText(sucesso
                        ? "Restauração solicitada."
                        : "Falha ao restaurar.");

            } else {

                int resultado = servico.getStatus();

                status.setText(resultado == 1
                        ? "Serviço respondeu. Original salva: "
                            + larguraOriginal + " x " + alturaOriginal
                        : "Falha ao consultar o serviço.");
            }

        } catch (NumberFormatException e) {
            status.setText("Digite números válidos.");

        } catch (RemoteException e) {
            servico = null;
            status.setText("Erro de comunicação com o serviço.");
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        handler.removeCallbacks(tempoLimite);

        Shizuku.removeRequestPermissionResultListener(
                listenerPermissao
        );

        if (vinculacaoSolicitada) {
            Shizuku.unbindUserService(
                    argumentos, conexao, true
            );
        }

        servico = null;
    }
                                     }
