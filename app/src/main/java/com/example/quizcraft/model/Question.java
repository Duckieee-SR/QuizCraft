package com.example.quizcraft.model;

/**
 * Modelo que representa uma Pergunta (Question) associada a um Quiz.
 * Relação 1-N com o Quiz.
 */
public class Question {
    long mId;
    long mQuizId;
    String mStatement;
    String mOptionA, mOptionB, mOptionC, mOptionD;
    int mCorrect; // 0=A, 1=B, 2=C, 3=D

    public final static String COL_ID        = "_id";
    public final static String COL_QUIZ_ID   = "c_quiz_id";
    public final static String COL_STATEMENT = "c_statement";
    public final static String COL_OPTION_A  = "c_option_a";
    public final static String COL_OPTION_B  = "c_option_b";
    public final static String COL_OPTION_C  = "c_option_c";
    public final static String COL_OPTION_D  = "c_option_d";
    public final static String COL_CORRECT   = "c_correct";
    public final static String T_QUESTIONS   = "t_questions";

    public Question(long pQuizId, String pStatement, String pA, String pB, String pC, String pD, int pCorrect) {
        this.mQuizId    = pQuizId;
        this.mStatement = pStatement.trim();
        this.mOptionA   = pA.trim();
        this.mOptionB   = pB.trim();
        this.mOptionC   = pC.trim();
        this.mOptionD   = pD.trim();
        this.mCorrect   = pCorrect;
        this.mId        = -1;
    }

    public Question(long pId, long pQuizId, String pStatement, String pA, String pB, String pC, String pD, int pCorrect) {
        this.mId        = pId;
        this.mQuizId    = pQuizId;
        this.mStatement = pStatement;
        this.mOptionA   = pA;
        this.mOptionB   = pB;
        this.mOptionC   = pC;
        this.mOptionD   = pD;
        this.mCorrect   = pCorrect;
    }

    public long getId() { return mId; }
    public long getQuizId() { return mQuizId; }
    public String getStatement() { return mStatement; }
    public String getOptionA() { return mOptionA; }
    public String getOptionB() { return mOptionB; }
    public String getOptionC() { return mOptionC; }
    public String getOptionD() { return mOptionD; }
    public int getCorrect() { return mCorrect; }

    public void setStatement(String s) { this.mStatement = s.trim(); }
    public void setOptions(String a, String b, String c, String d) {
        this.mOptionA = a.trim(); this.mOptionB = b.trim();
        this.mOptionC = c.trim(); this.mOptionD = d.trim();
    }
    public void setCorrect(int c) { this.mCorrect = c; }

    public String getOption(int idx) {
        switch (idx) {
            case 0: return mOptionA;
            case 1: return mOptionB;
            case 2: return mOptionC;
            case 3: return mOptionD;
            default: return "";
        }
    }

    @Override
    public String toString() { return mStatement; }
}