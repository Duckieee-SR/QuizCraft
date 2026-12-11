package com.example.quizcraft;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Quiz;
import com.example.quizcraft.util.AmUtil;

public class QuizEditActivity extends AppCompatActivity {

    EditText mEtTitle, mEtDescription, mEtCategory;
    Button mBtnSave;
    AmUtil mUtil;
    QuizDB mQuizDB;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_quiz_edit);
        init();
    }

    void init() {
        mUtil = new AmUtil(this);
        mEtTitle       = findViewById(R.id.idEtTitle);
        mEtDescription = findViewById(R.id.idEtDescription);
        mEtCategory    = findViewById(R.id.idEtCategory);
        mBtnSave       = findViewById(R.id.idBtnSave);

        Object[] a = {mEtTitle, mEtDescription, mEtCategory, mBtnSave};
        if (!mUtil.bQualityControlPass(a, "Erro no ecrã de edição")) return;

        mQuizDB = new QuizDB(this);

        mBtnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action_save();
            }
        });
    }

    void action_save() {
        String title = mEtTitle.getText().toString().trim();
        String desc  = mEtDescription.getText().toString().trim();
        String cat   = mEtCategory.getText().toString().trim();

        if (title.isEmpty()) {
            mUtil.fb("O título é obrigatório!");
            return;
        }

        Quiz q = new Quiz(title, desc, cat);
        long id = mQuizDB.insertQuiz(q);

        if (id != -1) {
            mUtil.fb("Quiz guardado com sucesso!");
            finish(); // Fecha este ecrã e volta ao MainActivity
        } else {
            mUtil.fb("Erro ao guardar o quiz.");
        }
    }
}