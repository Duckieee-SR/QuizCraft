package com.example.quizcraft;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.example.quizcraft.model.Quiz;
import java.util.ArrayList;

public class QuizAdapter extends ArrayAdapter<Quiz> {
    public QuizAdapter(Context context, ArrayList<Quiz> quizzes) {
        super(context, 0, quizzes);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Quiz q = getItem(position);
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_quiz, parent, false);
        }
        TextView tvTitle = convertView.findViewById(R.id.idTvItemTitle);
        TextView tvCat = convertView.findViewById(R.id.idTvItemCategory);

        tvTitle.setText(q.getTitle());
        tvCat.setText(q.getCategory().isEmpty() ? getContext().getString(R.string.str_no_category) : q.getCategory());

        return convertView;
    }
}