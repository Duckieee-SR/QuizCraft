package com.example.quizcraft.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.quizcraft.model.Attempt;
import com.example.quizcraft.model.Question;
import com.example.quizcraft.model.Quiz;

import java.util.ArrayList;

public class QuizDB extends SQLiteOpenHelper {

    public final static String DB_NAME    = "QUIZCRAFT.DB";
    public final static int    DB_VERSION = 1;
    public final static String STAMP      = "@QuizDB";

    // Aliases Quiz
    public final static String KEY_Q_TITLE       = Quiz.COL_TITLE;
    public final static String KEY_Q_DESCRIPTION = Quiz.COL_DESCRIPTION;
    public final static String KEY_Q_CATEGORY    = Quiz.COL_CATEGORY;
    public final static String KEY_Q_CREATED_AT  = Quiz.COL_CREATED_AT;

    public QuizDB(Context ctx) {
        super(ctx, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db_install(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        if (newV > oldV) {
            db_destroy(db);
            db_install(db);
        }
    }

    public boolean db_destroy(SQLiteDatabase db) {
        try {
            if (db != null) {
                db.execSQL("DROP TABLE IF EXISTS " + Question.T_QUESTIONS + ";");
                db.execSQL("DROP TABLE IF EXISTS " + Attempt.T_ATTEMPTS + ";");
                db.execSQL("DROP TABLE IF EXISTS " + Quiz.T_QUIZZES + ";");
                return true;
            }
        } catch (Exception e) {
            Log.e(STAMP, e.toString());
        }
        return false;
    }

    public boolean db_install(SQLiteDatabase db) {
        String qQuizzes = String.format(
                "CREATE TABLE IF NOT EXISTS %s (\n" +
                        "%s INTEGER PRIMARY KEY NOT NULL,\n" +
                        "%s TEXT NOT NULL,\n" +
                        "%s TEXT,\n" +
                        "%s TEXT,\n" +
                        "%s INTEGER NOT NULL\n);",
                Quiz.T_QUIZZES, Quiz.COL_ID, Quiz.COL_TITLE,
                Quiz.COL_DESCRIPTION, Quiz.COL_CATEGORY, Quiz.COL_CREATED_AT);

        String qQuestions = String.format(
                "CREATE TABLE IF NOT EXISTS %s (\n" +
                        "%s INTEGER PRIMARY KEY NOT NULL,\n" +
                        "%s INTEGER NOT NULL,\n" +
                        "%s TEXT NOT NULL,\n" +
                        "%s TEXT NOT NULL,\n%s TEXT NOT NULL,\n" +
                        "%s TEXT NOT NULL,\n%s TEXT NOT NULL,\n" +
                        "%s INTEGER NOT NULL\n);",
                Question.T_QUESTIONS, Question.COL_ID, Question.COL_QUIZ_ID,
                Question.COL_STATEMENT, Question.COL_OPTION_A, Question.COL_OPTION_B,
                Question.COL_OPTION_C, Question.COL_OPTION_D, Question.COL_CORRECT);

        String qAttempts = String.format(
                "CREATE TABLE IF NOT EXISTS %s (\n" +
                        "%s INTEGER PRIMARY KEY NOT NULL,\n" +
                        "%s INTEGER NOT NULL,\n" +
                        "%s INTEGER NOT NULL,\n" +
                        "%s INTEGER NOT NULL,\n" +
                        "%s INTEGER NOT NULL\n);",
                Attempt.T_ATTEMPTS, Attempt.COL_ID, Attempt.COL_QUIZ_ID,
                Attempt.COL_DATE, Attempt.COL_SCORE, Attempt.COL_TOTAL);

        try {
            if (db != null) {
                db.execSQL(qQuizzes);
                db.execSQL(qQuestions);
                db.execSQL(qAttempts);
                return true;
            }
        } catch (Exception e) {
            Log.e(STAMP, e.toString());
        }
        return false;
    }

    // ---------- CRUD: Quiz ----------
    public long insertQuiz(Quiz q) {
        long whereInserted = -1;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            if (db != null) {
                ContentValues cvs = new ContentValues();
                cvs.put(KEY_Q_TITLE,       q.getTitle());
                cvs.put(KEY_Q_DESCRIPTION, q.getDescription());
                cvs.put(KEY_Q_CATEGORY,    q.getCategory());
                cvs.put(KEY_Q_CREATED_AT,  q.getCreatedAt());
                whereInserted = db.insert(Quiz.T_QUIZZES, null, cvs);
                db.close();
            }
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return whereInserted;
    }

    public ArrayList<Quiz> selectAllQuizzes() {
        ArrayList<Quiz> res = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(Quiz.T_QUIZZES, null, null, null,
                    null, null, Quiz.COL_CREATED_AT + " DESC");
            while (c.moveToNext()) {
                res.add(new Quiz(
                        c.getLong(c.getColumnIndex(Quiz.COL_ID)),
                        c.getString(c.getColumnIndex(Quiz.COL_TITLE)),
                        c.getString(c.getColumnIndex(Quiz.COL_DESCRIPTION)),
                        c.getString(c.getColumnIndex(Quiz.COL_CATEGORY)),
                        c.getLong(c.getColumnIndex(Quiz.COL_CREATED_AT))
                ));
            }
            c.close(); db.close();
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return res;
    }

    // ---------- CRUD: Question ----------
    public ArrayList<Question> selectQuestionsByQuiz(long quizId) {
        ArrayList<Question> res = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(Question.T_QUESTIONS, null,
                    Question.COL_QUIZ_ID + "=?",
                    new String[]{String.valueOf(quizId)},
                    null, null, Question.COL_ID + " ASC");
            while (c.moveToNext()) {
                res.add(new Question(
                        c.getLong(c.getColumnIndex(Question.COL_ID)),
                        c.getLong(c.getColumnIndex(Question.COL_QUIZ_ID)),
                        c.getString(c.getColumnIndex(Question.COL_STATEMENT)),
                        c.getString(c.getColumnIndex(Question.COL_OPTION_A)),
                        c.getString(c.getColumnIndex(Question.COL_OPTION_B)),
                        c.getString(c.getColumnIndex(Question.COL_OPTION_C)),
                        c.getString(c.getColumnIndex(Question.COL_OPTION_D)),
                        c.getInt(c.getColumnIndex(Question.COL_CORRECT))
                ));
            }
            c.close(); db.close();
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return res;
    }

    // ---------- CRUD: Question (Insert) ----------
    public long insertQuestion(Question q) {
        long whereInserted = -1;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            if (db != null) {
                ContentValues cvs = new ContentValues();
                cvs.put(Question.COL_QUIZ_ID,   q.getQuizId());
                cvs.put(Question.COL_STATEMENT, q.getStatement());
                cvs.put(Question.COL_OPTION_A,  q.getOptionA());
                cvs.put(Question.COL_OPTION_B,  q.getOptionB());
                cvs.put(Question.COL_OPTION_C,  q.getOptionC());
                cvs.put(Question.COL_OPTION_D,  q.getOptionD());
                cvs.put(Question.COL_CORRECT,   q.getCorrect());
                whereInserted = db.insert(Question.T_QUESTIONS, null, cvs);
                db.close();
            }
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return whereInserted;
    }

    // ---------- CRUD: Attempt ----------
    public long insertAttempt(Attempt a) {
        long whereInserted = -1;
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            if (db != null) {
                ContentValues cvs = new ContentValues();
                cvs.put(Attempt.COL_QUIZ_ID, a.getQuizId());
                cvs.put(Attempt.COL_DATE,    a.getDate());
                cvs.put(Attempt.COL_SCORE,   a.getScore());
                cvs.put(Attempt.COL_TOTAL,   a.getTotal());
                whereInserted = db.insert(Attempt.T_ATTEMPTS, null, cvs);
                db.close();
            }
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return whereInserted;
    }

    public ArrayList<Attempt> selectAttemptsByQuiz(long quizId) {
        ArrayList<Attempt> res = new ArrayList<>();
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            Cursor c = db.query(Attempt.T_ATTEMPTS, null,
                    Attempt.COL_QUIZ_ID + "=?",
                    new String[]{String.valueOf(quizId)},
                    null, null, Attempt.COL_DATE + " DESC");
            while (c.moveToNext()) {
                res.add(new Attempt(
                        c.getLong(c.getColumnIndex(Attempt.COL_ID)),
                        c.getLong(c.getColumnIndex(Attempt.COL_QUIZ_ID)),
                        c.getLong(c.getColumnIndex(Attempt.COL_DATE)),
                        c.getInt(c.getColumnIndex(Attempt.COL_SCORE)),
                        c.getInt(c.getColumnIndex(Attempt.COL_TOTAL))
                ));
            }
            c.close(); db.close();
        } catch (Exception e) { Log.e(STAMP, e.toString()); }
        return res;
    }

    // ---------- CRUD: Delete ----------
    public boolean deleteQuiz(long id) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            // 1. Apagar as perguntas associadas a este quiz
            db.delete(Question.T_QUESTIONS, Question.COL_QUIZ_ID + "=?", new String[]{String.valueOf(id)});
            // 2. Apagar o histórico de tentativas deste quiz
            db.delete(Attempt.T_ATTEMPTS, Attempt.COL_QUIZ_ID + "=?", new String[]{String.valueOf(id)});
            // 3. Apagar o quiz
            int rows = db.delete(Quiz.T_QUIZZES, Quiz.COL_ID + "=?", new String[]{String.valueOf(id)});
            db.close();
            return rows > 0;
        } catch (Exception e) {
            Log.e(STAMP, e.toString());
            return false;
        }
    }

    public boolean deleteQuestion(long id) {
        try {
            SQLiteDatabase db = this.getWritableDatabase();
            int rows = db.delete(Question.T_QUESTIONS, Question.COL_ID + "=?", new String[]{String.valueOf(id)});
            db.close();
            return rows > 0;
        } catch (Exception e) {
            Log.e(STAMP, e.toString());
            return false;
        }
    }
}