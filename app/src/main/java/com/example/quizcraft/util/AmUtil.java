package com.example.quizcraft.util;

import android.content.Context;
import android.widget.Toast;

public class AmUtil {
    private Context mContext;

    public AmUtil(Context ctx) {
        this.mContext = ctx;
    }

    // Valida se algum objeto do array é nulo (fail-fast)
    public boolean bQualityControlPass(Object[] objs, String msg) {
        for (Object o : objs) {
            if (o == null) {
                fb(msg);
                return false;
            }
        }
        return true;
    }

    // Mostra uma mensagem rápida no ecrã
    public void fb(String msg) {
        Toast.makeText(mContext, msg, Toast.LENGTH_SHORT).show();
    }
}