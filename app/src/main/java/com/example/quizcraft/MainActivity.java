package com.example.quizcraft;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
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

        android.content.SharedPreferences prefs = getSharedPreferences("QuizCraftPrefs", MODE_PRIVATE);
        String lang = prefs.getString("app_lang", "pt");
        androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                androidx.core.os.LocaleListCompat.forLanguageTags(lang));

        Object[] aRelevant = {mTvDashboard, mLvQuizzes, mFabAdd};
        boolean bOK = mUtil.bQualityControlPass(aRelevant, "Erro ao carregar ecrã");

        if (bOK) {
            mQuizDB = new QuizDB(this);
            mQuizzes = new ArrayList<>();
            mAd = new QuizAdapter(this, mQuizzes);
            mLvQuizzes.setAdapter(mAd);

            mFabAdd.setOnClickListener(v -> {
                Intent i = new Intent(MainActivity.this, QuizEditActivity.class);
                startActivityForResult(i, REQ_QUIZ_EDIT);
            });

            mLvQuizzes.setOnItemClickListener((parent, view, pos, id) -> {
                Quiz q = mQuizzes.get(pos);
                Intent i = new Intent(MainActivity.this, QuestionListActivity.class);
                i.putExtra("quizId", q.getId());
                startActivity(i);
            });

            mLvQuizzes.setOnItemLongClickListener((parent, view, position, id) -> {
                final Quiz quizSelecionado = mQuizzes.get(position);
                String[] opcoes = {"Editar Quiz", "Apagar Quiz"};

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(quizSelecionado.getTitle())
                        .setItems(opcoes, (dialog, which) -> {
                            if (which == 0) {
                                Intent i = new Intent(MainActivity.this, QuizEditActivity.class);
                                i.putExtra("quizId", quizSelecionado.getId());
                                startActivityForResult(i, REQ_QUIZ_EDIT);
                            } else {
                                mQuizDB.deleteQuiz(quizSelecionado.getId());
                                refresh();
                                mUtil.fb("Quiz apagado!");
                            }
                        })
                        .show();
                return true;
            });

            refresh();
        }
    }

    void refresh() {
        mQuizzes.clear();
        mQuizzes.addAll(mQuizDB.selectAllQuizzes());
        mAd.notifyDataSetChanged();
        mTvDashboard.setText(getString(R.string.str_dashboard_title) + " (" + mQuizzes.size() + ")");
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == REQ_QUIZ_EDIT) {
            refresh();
        }
    }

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
            android.content.SharedPreferences prefs =
                    getSharedPreferences("QuizCraftPrefs", MODE_PRIVATE);
            boolean current = prefs.getBoolean("timer_enabled", true);
            boolean novo = !current;
            prefs.edit().putBoolean("timer_enabled", novo).apply();

            mUtil.fb(novo ? getString(R.string.str_timer_on)
                    : getString(R.string.str_timer_off));
            return true;
        }
        if (item.getItemId() == R.id.action_toggle_language) {
            android.content.SharedPreferences prefs = getSharedPreferences("QuizCraftPrefs", MODE_PRIVATE);
            String current = prefs.getString("app_lang", "pt");
            String next = current.equals("pt") ? "en" : "pt";
            prefs.edit().putString("app_lang", next).apply();

            androidx.appcompat.app.AppCompatDelegate.setApplicationLocales(
                    androidx.core.os.LocaleListCompat.forLanguageTags(next));

            mUtil.fb(next.equals("pt") ? getString(R.string.str_lang_pt)
                    : getString(R.string.str_lang_en));
            recreate(); // garante que o menu/ecrã atualiza de imediato
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void actionQuit() {
        new AlertDialog.Builder(this)
                .setTitle("Sair")
                .setMessage("Queres mesmo sair da aplicação?")
                .setPositiveButton(android.R.string.yes, (d, w) -> finishAffinity())
                .setNegativeButton(android.R.string.no, null)
                .show();
    }
}