package com.example.quizcraft;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.quizcraft.data.QuizDB;
import com.example.quizcraft.model.Attempt;
import com.example.quizcraft.util.AmUtil;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_history);

        AmUtil util = new AmUtil(this);
        ListView lv = findViewById(R.id.idLvHistory);

        if (!util.bQualityControlPass(new Object[]{lv}, "Erro")) return;

        long quizId = getIntent().getLongExtra("quizId", -1);
        QuizDB db = new QuizDB(this);

        // O metodo selectAttemptsByQuiz já foi criado no teu QuizDB.java
        ArrayList<Attempt> attempts = db.selectAttemptsByQuiz(quizId);

        ArrayAdapter<Attempt> ad = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, attempts);
        lv.setAdapter(ad);
    }
}