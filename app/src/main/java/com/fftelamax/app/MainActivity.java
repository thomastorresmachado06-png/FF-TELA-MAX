package com.fftelamax.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(1);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(30, 30, 30, 30);
        layout.setBackgroundColor(Color.rgb(15, 15, 15));

        TextView title = new TextView(this);
        title.setText("FF TELA MAX");
        title.setTextColor(Color.RED);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Personalize sua experiência");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setTextSize(16);

        EditText largura = new EditText(this);
        largura.setHint("Largura");
        largura.setInputType(2);

        EditText altura = new EditText(this);
        altura.setHint("Altura");
        altura.setInputType(2);

        Button salvar = new Button(this);
        salvar.setText("SALVAR");

        salvar.setOnClickListener(v ->
            Toast.makeText(this,
            "Configuração registrada!",
            Toast.LENGTH_SHORT).show()
        );

        layout.addView(title);
        layout.addView(subtitle);
        layout.addView(largura);
        layout.addView(altura);
        layout.addView(salvar);

        setContentView(layout);
    }
}
