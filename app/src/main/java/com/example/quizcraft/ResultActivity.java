package com.example.quizcraft;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.util.AmUtil;

public class ResultActivity extends AppCompatActivity {

    TextView mTvResult;
    Button mBtnBack;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_result);

        AmUtil util = new AmUtil(this);
        mTvResult = findViewById(R.id.idTvResult);
        mBtnBack = findViewById(R.id.idBtnBack);

        Object[] a = {mTvResult, mBtnBack};
        if (!util.bQualityControlPass(a, "Erro no resultado")) return;

        int score = getIntent().getIntExtra("score", 0);
        int total = getIntent().getIntExtra("total", 0);

        mTvResult.setText(score + " / " + total);

        mBtnBack.setOnClickListener(v -> {
            // Volta à MainActivity limpando a pilha de navegação
            android.content.Intent i = new android.content.Intent(this, MainActivity.class);
            i.setFlags(android.content.Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        });
    }
}