package com.example.tvmag;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ShowAdapter extends ArrayAdapter<Show> {

    public ShowAdapter(Context context, ArrayList<Show> shows) {
        super(context, 0, shows);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.dit_show, parent, false);
        }

        Show show = getItem(position);

        TextView tvRowTitle = convertView.findViewById(R.id.tvRowTitle);
        TextView tvRowCategory = convertView.findViewById(R.id.tvRowCategory);
        TextView tvRowMinutes = convertView.findViewById(R.id.tvRowMinutes);
        TextView tvRowRec = convertView.findViewById(R.id.tvRowRec);

        tvRowTitle.setText(show.getTitle());
        tvRowCategory.setText("דירוג:" + show.getCategory());
        tvRowMinutes.setText("נמצא בפרק " + show.getMinutes());
        tvRowRec.setText(". האם ממליץ: " + show.getRec());

        return convertView;
    }
}