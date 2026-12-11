package com.example.quizcraft;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Question;
import com.example.quizcraft.util.AmUtil;

public class QuestionEditActivity extends AppCompatActivity {

    EditText mEtStatement, mEtA, mEtB, mEtC, mEtD;
    RadioGroup mRgCorrect;
    Button mBtnSaveQ;

    AmUtil mUtil;
    QuizDB mQuizDB;
    long mQuizId;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_question_edit);
        init();
    }

    void init() {
        mUtil = new AmUtil(this);
        mEtStatement = findViewById(R.id.idEtStatement);
        mEtA = findViewById(R.id.idEtA); mEtB = findViewById(R.id.idEtB);
        mEtC = findViewById(R.id.idEtC); mEtD = findViewById(R.id.idEtD);
        mRgCorrect = findViewById(R.id.idRgCorrect);
        mBtnSaveQ = findViewById(R.id.idBtnSaveQ);

        Object[] a = {mEtStatement, mEtA, mEtB, mEtC, mEtD, mRgCorrect, mBtnSaveQ};
        if (!mUtil.bQualityControlPass(a, "Erro no formulário")) return;

        mQuizDB = new QuizDB(this);
        mQuizId = getIntent().getLongExtra("quizId", -1);

        mBtnSaveQ.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                action_save();
            }
        });
    }

    void action_save() {
        String stmt = mEtStatement.getText().toString().trim();
        String a = mEtA.getText().toString().trim();
        String b = mEtB.getText().toString().trim();
        String c = mEtC.getText().toString().trim();
        String d = mEtD.getText().toString().trim();

        if (stmt.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            mUtil.fb("Preenche todos os campos!");
            return;
        }

        int correct = 0;
        int checkedId = mRgCorrect.getCheckedRadioButtonId();
        if (checkedId == R.id.idRbA) correct = 0;
        else if (checkedId == R.id.idRbB) correct = 1;
        else if (checkedId == R.id.idRbC) correct = 2;
        else if (checkedId == R.id.idRbD) correct = 3;
        else {
            mUtil.fb("Escolhe a resposta correta!");
            return;
        }

        Question q = new Question(mQuizId, stmt, a, b, c, d, correct);
        long id = mQuizDB.insertQuestion(q);

        if (id != -1) {
            mUtil.fb("Pergunta guardada!");
            finish(); // Volta para a lista de perguntas
        } else {
            mUtil.fb("Erro ao guardar.");
        }
    }
}