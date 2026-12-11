package com.example.quizcraft.model;

import android.annotation.SuppressLint;
import android.text.format.DateFormat;

/**
 * Modelo que representa uma Tentativa (Attempt) de jogo.
 * Guarda o histórico de resultados.
 */
public class Attempt {
    long mId;
    long mQuizId;
    long mDate;
    int  mScore;
    int  mTotal;

    public final static String COL_ID     = "_id";
    public final static String COL_QUIZ_ID= "c_quiz_id";
    public final static String COL_DATE   = "c_date";
    public final static String COL_SCORE  = "c_score";
    public final static String COL_TOTAL  = "c_total";
    public final static String T_ATTEMPTS = "t_attempts";

    public Attempt(long pQuizId, int pScore, int pTotal) {
        this.mQuizId = pQuizId;
        this.mDate   = System.currentTimeMillis();
        this.mScore  = pScore;
        this.mTotal  = pTotal;
        this.mId     = -1;
    }

    public Attempt(long pId, long pQuizId, long pDate, int pScore, int pTotal) {
        this.mId      = pId;
        this.mQuizId  = pQuizId;
        this.mDate    = pDate;
        this.mScore   = pScore;
        this.mTotal   = pTotal;
    }

    public long getId() { return mId; }
    public long getQuizId() { return mQuizId; }
    public long getDate() { return mDate; }
    public int getScore() { return mScore; }
    public int getTotal() { return mTotal; }

    @SuppressLint("DefaultLocale")
    @Override
    public String toString() {
        // Formatação da data para aparecer na ListView
        return String.format("%d/%d  (%s)", mScore, mTotal, DateFormat.format("dd/MM/yyyy HH:mm", mDate));
    }
}