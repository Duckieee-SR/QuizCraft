package com.example.quizcraft;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Attempt;
import com.example.quizcraft.model.Question;
import com.example.quizcraft.util.AmUtil;

import java.util.ArrayList;
import java.util.Collections;

public class PlayActivity extends AppCompatActivity {

    TextView mTvProgress, mTvStatement, mTvTimer;
    Button mBtnA, mBtnB, mBtnC, mBtnD;

    AmUtil mUtil;
    QuizDB mQuizDB;
    long mQuizId;
    ArrayList<Question> mQuestions;
    int mIndex = 0;
    int mScore = 0;
    boolean mTimerEnabled = true;

    CountDownTimer mTimer;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_play);
        init();
    }

    void init() {
        mUtil = new AmUtil(this);

        // Ligar as Views do XML
        mTvProgress  = findViewById(R.id.idTvProgress);
        mTvStatement = findViewById(R.id.idTvStatement);
        mTvTimer     = findViewById(R.id.idTvTimer);
        mBtnA = findViewById(R.id.idBtnA);
        mBtnB = findViewById(R.id.idBtnB);
        mBtnC = findViewById(R.id.idBtnC);
        mBtnD = findViewById(R.id.idBtnD);

        Object[] a = {mTvProgress, mTvStatement, mTvTimer, mBtnA, mBtnB, mBtnC, mBtnD};
        if (!mUtil.bQualityControlPass(a, "Erro ao carregar o ecrã de jogo")) return;

        mQuizDB = new QuizDB(this);
        mQuizId = getIntent().getLongExtra("quizId", -1);
        mQuestions = mQuizDB.selectQuestionsByQuiz(mQuizId);

        if (mQuestions.isEmpty()) {
            mUtil.fb("Este quiz não tem perguntas!");
            finish();
            return;
        }

        Collections.shuffle(mQuestions); // Baralha as perguntas

        // Listener para os botões
        View.OnClickListener click = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int chosen = -1;
                if (v == mBtnA) chosen = 0;
                else if (v == mBtnB) chosen = 1;
                else if (v == mBtnC) chosen = 2;
                else if (v == mBtnD) chosen = 3;

                onAnswer(chosen, v);
            }
        };

        mBtnA.setOnClickListener(click);
        mBtnB.setOnClickListener(click);
        mBtnC.setOnClickListener(click);
        mBtnD.setOnClickListener(click);

        android.content.SharedPreferences prefs = getSharedPreferences("QuizCraftPrefs", MODE_PRIVATE);
        mTimerEnabled = prefs.getBoolean("timer_enabled", true);

        showCurrent();
    }

    void showCurrent() {
        // Reset visual antes de mostrar a nova pergunta
        resetButtonColors();

        Question q = mQuestions.get(mIndex);
        mTvProgress.setText("Pergunta " + (mIndex + 1) + " de " + mQuestions.size() + " | Score: " + mScore);
        mTvStatement.setText(q.getStatement());

        mBtnA.setText(q.getOptionA());
        mBtnB.setText(q.getOptionB());
        mBtnC.setText(q.getOptionC());
        mBtnD.setText(q.getOptionD());

        // Timer começa se ativado
        if (mTimerEnabled) {
            mTvTimer.setVisibility(View.VISIBLE);
            startTimer();
        } else {
            mTvTimer.setVisibility(View.GONE);
            if (mTimer != null) mTimer.cancel();
        }
    }

    void onAnswer(int chosen, View clickedButton) {
        if (mTimer != null) mTimer.cancel(); // Pára o timer logo que responde

        Question q = mQuestions.get(mIndex);
        Button[] botoes = {mBtnA, mBtnB, mBtnC, mBtnD};

        // Desativa todos os botões temporariamente para evitar duplo clique
        for (Button b : botoes) {
            b.setEnabled(false);
        }

        if (chosen == q.getCorrect()) {
            mScore++;
            if (clickedButton != null) {
                clickedButton.setBackgroundColor(ContextCompat.getColor(this, R.color.correct_green));
            }
            mUtil.fb("Correto! ✔");
            // Animação: Ecrã faz um pulse (aumenta e diminui)
            mTvStatement.animate().scaleX(1.05f).scaleY(1.05f).setDuration(150)
                    .withEndAction(() -> mTvStatement.animate().scaleX(1f).scaleY(1f).setDuration(150));
        } else {
            if (clickedButton != null) {
                clickedButton.setBackgroundColor(ContextCompat.getColor(this, R.color.wrong_red));
            }
            // Pinta a resposta correta a verde para o utilizador aprender
            botoes[q.getCorrect()].setBackgroundColor(ContextCompat.getColor(this, R.color.correct_green));

            mUtil.fb("Errado!");
            // Animação: Ecrã "treme" para a esquerda e direita
            mTvStatement.animate().translationX(10f).setDuration(50)
                    .withEndAction(() -> mTvStatement.animate().translationX(0f).setDuration(50));
        }

        // Espera 1.5 segundos para o utilizador ver o feedback, depois avança
        mTvStatement.postDelayed(() -> {
            mIndex++;
            if (mIndex >= mQuestions.size()) {
                finishGame();
            } else {
                showCurrent();
            }
        }, 1500);
    }

    void startTimer() {
        if (mTimer != null) mTimer.cancel();

        // Temporizador de 30 segundos (30000 ms), a atualizar a cada 1 segundo (1000 ms)
        mTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                mTvTimer.setText((millisUntilFinished / 1000) + "s");
            }

            @Override
            public void onFinish() {
                mTvTimer.setText("0s");
                mUtil.fb("Tempo esgotado! ⏰");
                onAnswer(-1, null); // Força uma resposta errada
            }
        }.start();
    }

    void resetButtonColors() {
        Button[] botoes = {mBtnA, mBtnB, mBtnC, mBtnD};
        for (Button b : botoes) {
            b.setEnabled(true); // Volta a ativar os botões
            // Volta a pintar os botões com a cor original do tema (o teu azul primário)
            b.setBackgroundColor(ContextCompat.getColor(this, R.color.primary_color));
        }
    }

    void finishGame() {
        // Guarda a tentativa no histórico
        mQuizDB.insertAttempt(new Attempt(mQuizId, mScore, mQuestions.size()));

        Intent i = new Intent(this, ResultActivity.class);
        i.putExtra("score", mScore);
        i.putExtra("total", mQuestions.size());
        startActivity(i);
        finish(); // Fecha o jogo para não voltar atrás com o botão "back"
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mTimer != null) {
            mTimer.cancel(); // Importante: cancelar o timer se a activity for fechada
        }
    }
}