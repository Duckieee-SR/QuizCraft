package com.example.quizcraft;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Question;
import com.example.quizcraft.model.Quiz;
import com.example.quizcraft.util.AmUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class QuestionListActivity extends AppCompatActivity {

    TextView mTvQuizTitle;
    ListView mLvQuestions;
    FloatingActionButton mFabAddQuestion;

    AmUtil mUtil;
    QuizDB mQuizDB;
    long mQuizId;
    ArrayList<Question> mQuestions;
    ArrayAdapter<Question> mAd;

    Button mBtnPlay, mBtnHistory;

    private static final int REQ_Q_EDIT = 200;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_question_list);
        init();
    }

    void init() {
        mUtil = new AmUtil(this);
        mTvQuizTitle    = findViewById(R.id.idTvQuizTitle);
        mLvQuestions    = findViewById(R.id.idLvQuestions);
        mFabAddQuestion = findViewById(R.id.idFabAddQuestion);
        mBtnPlay = findViewById(R.id.idBtnPlay);
        mBtnHistory = findViewById(R.id.idBtnHistory);

        Object[] a = {mTvQuizTitle, mLvQuestions, mFabAddQuestion, mBtnPlay, mBtnHistory};
        if (!mUtil.bQualityControlPass(a, "Erro no ecrã de perguntas")) return;

        mQuizDB = new QuizDB(this);
        mQuizId = getIntent().getLongExtra("quizId", -1);

        mQuestions = new ArrayList<>();
        mAd = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, mQuestions);
        mLvQuestions.setAdapter(mAd);

        mFabAddQuestion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(QuestionListActivity.this, QuestionEditActivity.class);
                i.putExtra("quizId", mQuizId);
                startActivityForResult(i, REQ_Q_EDIT);
            }
        });

        // Long-Click para apagar a Pergunta
        mLvQuestions.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                final Question perguntaSelecionada = mQuestions.get(position);

                new androidx.appcompat.app.AlertDialog.Builder(QuestionListActivity.this)
                        .setTitle("Apagar Pergunta")
                        .setMessage("Tens a certeza que queres apagar esta pergunta?\n\n\"" + perguntaSelecionada.getStatement() + "\"")
                        .setPositiveButton("Sim, apagar", (dialog, which) -> {
                            mQuizDB.deleteQuestion(perguntaSelecionada.getId());
                            refresh(); // Atualiza a lista no ecrã
                            mUtil.fb("Pergunta apagada!");
                        })
                        .setNegativeButton("Cancelar", null)
                        .show();

                return true;
            }
        });

        mBtnPlay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mQuestions.isEmpty()) {
                    mUtil.fb("Adiciona perguntas primeiro!");
                    return;
                }
                Intent i = new Intent(QuestionListActivity.this, PlayActivity.class);
                i.putExtra("quizId", mQuizId);
                startActivity(i);
            }
        });

        mBtnHistory.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(QuestionListActivity.this, HistoryActivity.class);
                i.putExtra("quizId", mQuizId);
                startActivity(i);
            }
        });

        refresh();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_Q_EDIT) refresh();
    }

    void refresh() {
        mQuestions.clear();
        mQuestions.addAll(mQuizDB.selectQuestionsByQuiz(mQuizId));
        mAd.notifyDataSetChanged();
        mTvQuizTitle.setText("Perguntas (" + mQuestions.size() + ")");
    }
}