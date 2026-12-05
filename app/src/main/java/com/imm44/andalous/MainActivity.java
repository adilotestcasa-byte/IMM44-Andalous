
package com.imm44.andalous;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.DecimalFormat;

public class MainActivity extends Activity {

    SharedPreferences prefs;
    LinearLayout layout;
    TextView balance, contributions, expenses;
    double totalIn, totalOut;

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("IMM44_DATA", MODE_PRIVATE);
        totalIn = Double.longBitsToDouble(
            prefs.getLong("income", Double.doubleToLongBits(0)));
        totalOut = Double.longBitsToDouble(
            prefs.getLong("expenses", Double.doubleToLongBits(0)));

        createInterface();
    }

    void createInterface() {
        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 30);
        layout.setBackgroundColor(Color.rgb(246, 247, 249));
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("IMM44 - Andalous");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(30, 65, 100));
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 20, 10, 10);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("إدارة العمارة وصندوق المساهمات");
        subtitle.setTextSize(17);
        subtitle.setTextColor(Color.DKGRAY);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addSpace();

        balance = createCard("الرصيد المتبقي");
        contributions = createCard("مجموع المساهمات");
        expenses = createCard("مجموع المصاريف");

        addSpace();

        addButton("＋ تسجيل مساهمة جديدة", Color.rgb(35, 145, 90),
            new Runnable() {
                public void run() {
                    showAmountDialog(true);
                }
            });

        addButton("− تسجيل مصروف جديد", Color.rgb(190, 75, 65),
            new Runnable() {
                public void run() {
                    showAmountDialog(false);
                }
            });

        addButton("تحديث عرض الرصيد", Color.rgb(45, 100, 160),
            new Runnable() {
                public void run() {
                    updateBalance();
                }
            });

        addSpace();

        TextView footer = new TextView(this);
        footer.setText("IMM44-Andalous | يعمل دون إنترنت");
        footer.setTextSize(13);
        footer.setTextColor(Color.GRAY);
        footer.setGravity(Gravity.CENTER);
        layout.addView(footer);

        updateBalance();
    }

    TextView createCard(String name) {
        TextView card = new TextView(this);
        card.setText(name);
        card.setTextSize(19);
        card.setTextColor(Color.rgb(35, 55, 75));
        card.setGravity(Gravity.CENTER);
        card.setPadding(15, 25, 15, 25);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);
        layout.addView(card, params);

        return card;
    }

    void addButton(String text, int color, final Runnable action) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(color));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 8, 0, 8);
        layout.addView(button, params);

        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                action.run();
            }
        });
    }

    void showAmountDialog(final boolean income) {
        final EditText amount = new EditText(this);
        amount.setHint("المبلغ بالدرهم DH");
        amount.setInputType(8194);

        new AlertDialog.Builder(this)
            .setTitle(income ? "تسجيل مساهمة" : "تسجيل مصروف")
            .setView(amount)
            .setPositiveButton("حفظ", (dialog, which) -> {
                try {
                    double value = Double.parseDouble(
                        amount.getText().toString().replace(',', '.'));

                    if (value <= 0) return;

                    if (income) totalIn += value;
                    else totalOut += value;

                    prefs.edit()
                        .putLong("income",
                            Double.doubleToLongBits(totalIn))
                        .putLong("expenses",
                            Double.doubleToLongBits(totalOut))
                        .apply();

                    updateBalance();

                } catch (Exception e) {
                    Toast.makeText(this, "أدخل مبلغاً صحيحاً",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("إلغاء", null)
            .show();
    }

    void updateBalance() {
        balance.setText("الرصيد المتبقي\n" +
            format.format(totalIn - totalOut) + " DH");

        contributions.setText("مجموع المساهمات\n" +
            format.format(totalIn) + " DH");

        expenses.setText("مجموع المصاريف\n" +
            format.format(totalOut) + " DH");
    }

    void addSpace() {
        View space = new View(this);
        layout.addView(space,
            new LinearLayout.LayoutParams(1, 20));
    }
}
