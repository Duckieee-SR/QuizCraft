package com.example.quizcraft.model;

/**
 * Modelo que representa um Quiz.
 * Contém os atributos base e as constantes para mapeamento da Base de Dados.
 */
public class Quiz {
    long mId;
    String mTitle;
    String mDescription;
    String mCategory;
    long mCreatedAt;

    // Contrato de Base de Dados (Nomes das colunas)
    public final static String COL_ID          = "_id";
    public final static String COL_TITLE       = "c_title";
    public final static String COL_DESCRIPTION = "c_description";
    public final static String COL_CATEGORY    = "c_category";
    public final static String COL_CREATED_AT  = "c_created_at";
    public final static String T_QUIZZES       = "t_quizzes";

    public Quiz(String pTitle, String pDescription, String pCategory) {
        this.mTitle       = pTitle.trim();
        this.mDescription = pDescription.trim();
        this.mCategory    = pCategory.trim();
        this.mCreatedAt   = System.currentTimeMillis();
        this.mId          = -1;
    }

    public Quiz(long pId, String pTitle, String pDescription, String pCategory, long pCreatedAt) {
        this.mId          = pId;
        this.mTitle       = pTitle;
        this.mDescription = pDescription;
        this.mCategory    = pCategory;
        this.mCreatedAt   = pCreatedAt;
    }

    public long getId() { return mId; }
    public String getTitle() { return mTitle; }
    public String getDescription() { return mDescription; }
    public String getCategory() { return mCategory; }
    public long getCreatedAt() { return mCreatedAt; }

    public void setTitle(String t) { this.mTitle = t.trim(); }
    public void setDescription(String d) { this.mDescription = d.trim(); }
    public void setCategory(String c) { this.mCategory = c.trim(); }

    @Override
    public String toString() {
        return String.format("%s  [%s]", mTitle, mCategory);
    }
}