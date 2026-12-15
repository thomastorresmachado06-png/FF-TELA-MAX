
package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.widget.*;

public class MainActivity extends Activity {

    EditText largura, altura;
    TextView resultado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        subtitulo.setText("CONFIGURAÇÃO DE TELA");
        subtitulo.setTextColor(Color.WHITE);
        subtitulo.setTextSize(17);
        subtitulo.setGravity(Gravity.CENTER);

        largura = new EditText(this);
        largura.setHint("Largura");
        largura.setInputType(2);
        largura.setTextColor(Color.WHITE);
        largura.setHintTextColor(Color.GRAY);

        altura = new EditText(this);
        altura.setHint("Altura");
        altura.setInputType(2);
        altura.setTextColor(Color.WHITE);
        altura.setHintTextColor(Color.GRAY);

        Button gerar = new Button(this);
        gerar.setText("GERAR COMANDO");

        resultado = new TextView(this);
        resultado.setTextColor(Color.WHITE);
        resultado.setTextSize(14);
        resultado.setPadding(0, 20, 0, 20);

        Button copiar = new Button(this);
        copiar.setText("COPIAR COMANDO");

        Button restaurar = new Button(this);
        restaurar.setText("COMANDO DE RESTAURAÇÃO");

        gerar.setOnClickListener(v -> {
            String w = largura.getText().toString().trim();
            String h = altura.getText().toString().trim();

            if (w.isEmpty() || h.isEmpty()) {
                Toast.makeText(this, "Preencha os dois campos",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                int width = Integer.parseInt(w);
                int height = Integer.parseInt(h);

                if (width <= 0 || height <= 0) {
                    throw new NumberFormatException();
                }

                resultado.setText(
                    "Comando gerado:\nadb shell wm size "
                    + width + "x" + height
                    + "\n\nA alteração precisa ser aplicada pelo ADB."
                );

            } catch (NumberFormatException e) {
                Toast.makeText(this, "Digite números válidos",
                    Toast.LENGTH_SHORT).show();
            }
        });

        copiar.setOnClickListener(v -> {
            String w = largura.getText().toString().trim();
            String h = altura.getText().toString().trim();

            if (w.isEmpty() || h.isEmpty()) {
                Toast.makeText(this, "Gere um comando primeiro",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            String comando = "adb shell wm size " + w + "x" + h;

            ClipboardManager clipboard =
                (ClipboardManager) getSystemService(
                    Context.CLIPBOARD_SERVICE);

            clipboard.setPrimaryClip(
                ClipData.newPlainText("Comando ADB", comando));

            Toast.makeText(this, "Comando copiado",
                Toast.LENGTH_SHORT).show();
        });

        restaurar.setOnClickListener(v -> {
            resultado.setText(
                "Para restaurar o tamanho padrão:\n"
                + "adb shell wm size reset\n\n"
                + "Execute esse comando pelo ADB."
            );
        });

        layout.addView(titulo);
        layout.addView(subtitulo);
        layout.addView(largura);
        layout.addView(altura);
        layout.addView(gerar);
        layout.addView(resultado);
        layout.addView(copiar);
        layout.addView(restaurar);

        setContentView(layout);
    }
                    }
