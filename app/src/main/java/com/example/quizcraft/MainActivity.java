package com.example.quizcraft;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Quiz;
import com.example.quizcraft.util.AmUtil;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    TextView mTvDashboard;
    ListView mLvQuizzes;
    FloatingActionButton mFabAdd;

    AmUtil mUtil;
    QuizDB mQuizDB;
    ArrayList<Quiz> mQuizzes;
    ArrayAdapter<Quiz> mAd;

    private static final int REQ_QUIZ_EDIT = 100;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        init();
    }

    void init() {
        mUtil = new AmUtil(this);
        mTvDashboard = findViewById(R.id.idTvDashboard);
        mLvQuizzes   = findViewById(R.id.idLvQuizzes);
        mFabAdd      = findViewById(R.id.idFabAdd);

        Object[] aRelevant = {mTvDashboard, mLvQuizzes, mFabAdd};
        boolean bOK = mUtil.bQualityControlPass(aRelevant, "Erro ao carregar ecrã");

        if (bOK) {
            mQuizDB = new QuizDB(this);
            mQuizzes = new ArrayList<>();
            mAd = new QuizAdapter(this, mQuizzes);
            mLvQuizzes.setAdapter(mAd);

            // Botão Flutuante para Adicionar
            mFabAdd.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent i = new Intent(MainActivity.this, QuizEditActivity.class);
                    startActivityForResult(i, REQ_QUIZ_EDIT);
                }
            });

            // Clicar num Quiz da lista (preparado para o próximo passo)
            mLvQuizzes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                @Override
                public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                    Quiz q = mQuizzes.get(pos);
                    mUtil.fb("Clicaste no quiz: " + q.getTitle());
                    mLvQuizzes.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                        @Override
                        public void onItemClick(AdapterView<?> p, View v, int pos, long id) {
                            Quiz q = mQuizzes.get(pos);
                            Intent i = new Intent(MainActivity.this, QuestionListActivity.class);
                            i.putExtra("quizId", q.getId()); // Passa o ID do quiz para o próximo ecrã
                            startActivity(i);
                        }
                    });
                }
            });

            // Long-Click para apagar o Quiz
            mLvQuizzes.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
                @Override
                public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                    final Quiz quizSelecionado = mQuizzes.get(position);

                    String[] opcoes = {"Editar Quiz", "Apagar Quiz"};

                    new androidx.appcompat.app.AlertDialog.Builder(MainActivity.this)
                            .setTitle(quizSelecionado.getTitle())
                            .setItems(opcoes, (dialog, which) -> {
                                if (which == 0) {
                                    // Abrir ecrã de edição
                                    Intent i = new Intent(MainActivity.this, QuizEditActivity.class);
                                    i.putExtra("quizId", quizSelecionado.getId());
                                    startActivityForResult(i, REQ_QUIZ_EDIT);
                                } else {
                                    // Apagar
                                    mQuizDB.deleteQuiz(quizSelecionado.getId());
                                    refresh();
                                    mUtil.fb("Quiz apagado!");
                                }
                            })
                            .show();
                    return true;
                }
            });
            refresh();
        }
    }

    // Atualiza a lista do ecrã com os dados da BD
    void refresh() {
        mQuizzes.clear();
        mQuizzes.addAll(mQuizDB.selectAllQuizzes());
        mAd.notifyDataSetChanged();
        mTvDashboard.setText("Os meus Quizzes (" + mQuizzes.size() + ")");
    }

    // Quando voltamos do QuizEditActivity, atualiza a lista
    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_QUIZ_EDIT) {
            refresh();
        }
    }

    // ---- Menu Sair ----
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_exit) {
            actionQuit();
            return true;
        }
        if (item.getItemId() == R.id.action_toggle_timer) {
            android.content.SharedPreferences prefs = getSharedPreferences("QuizCraftPrefs", MODE_PRIVATE);
            boolean current = prefs.getBoolean("timer_enabled", true);
            boolean novo = !current;
            prefs.edit().putBoolean("timer_enabled", novo).apply();

            mUtil.fb(novo ? getString(R.string.str_timer_on) : getString(R.string.str_timer_off));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}