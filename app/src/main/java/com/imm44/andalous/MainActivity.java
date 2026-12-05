
package com.imm44.andalous;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.text.InputType;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Calendar;

public class MainActivity extends Activity {

    SharedPreferences prefs;
    LinearLayout layout;
    TextView balance, contributions, expenses;

    double oldIncome, oldExpenses;
    int selectedYear;

    JSONArray records = new JSONArray();

    DecimalFormat format = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        prefs = getSharedPreferences("IMM44_DATA", MODE_PRIVATE);

        oldIncome = Double.longBitsToDouble(
            prefs.getLong("income", Double.doubleToLongBits(0)));

        oldExpenses = Double.longBitsToDouble(
            prefs.getLong("expenses", Double.doubleToLongBits(0)));

        selectedYear = Calendar.getInstance().get(Calendar.YEAR);

        loadRecords();
        createInterface();
    }

    void loadRecords() {
        try {
            records = new JSONArray(
                prefs.getString("transactions", "[]"));
        } catch (Exception e) {
            records = new JSONArray();
        }
    }

    void saveRecords() {
        prefs.edit()
            .putString("transactions", records.toString())
            .apply();
    }

    void createInterface() {

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(24, 30, 24, 30);
        layout.setBackgroundColor(Color.rgb(246,247,249));
        layout.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(layout);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("IMM44 - Andalous");
        title.setTextSize(27);
        title.setTextColor(Color.rgb(30,65,100));
        title.setGravity(Gravity.CENTER);
        title.setPadding(10,20,10,10);
        layout.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("إدارة العمارة وصندوق المساهمات");
        subtitle.setTextSize(17);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        addSpace();

        balance = createCard("الرصيد المتبقي");
        contributions = createCard("مجموع المساهمات");
        expenses = createCard("مجموع المصاريف");

        addSpace();

        addButton("＋ تسجيل مساهمة جديدة",
            Color.rgb(35,145,90), new Runnable() {
                public void run() {
                    showAddDialog(true);
                }
            });

        addButton("− تسجيل مصروف جديد",
            Color.rgb(190,75,65), new Runnable() {
                public void run() {
                    showAddDialog(false);
                }
            });

        addButton("📅 كشف المساهمات والعمليات السنوية",
            Color.rgb(45,100,160), new Runnable() {
                public void run() {
                    showYearDialog();
                }
            });

        addButton("عرض جميع العمليات",
            Color.rgb(75,85,105), new Runnable() {
                public void run() {
                    showRecords("");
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
        card.setTextColor(Color.rgb(35,55,75));
        card.setGravity(Gravity.CENTER);
        card.setPadding(15,25,15,25);
        card.setBackgroundColor(Color.WHITE);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1,-2);

        params.setMargins(0,8,0,8);
        layout.addView(card,params);

        return card;
    }

    void addButton(String text, int color,
                   final Runnable action) {

        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(16);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(color));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(-1,-2);

        params.setMargins(0,8,0,8);
        layout.addView(button,params);

        button.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) {
                action.run();
            }
        });
    }

    void showAddDialog(final boolean income) {

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(25,10,25,10);

        final EditText apartment = new EditText(this);
        apartment.setHint("رقم الشقة");
        apartment.setInputType(InputType.TYPE_CLASS_TEXT);
        box.addView(apartment);

        final EditText amount = new EditText(this);
        amount.setHint("المبلغ بالدرهم DH");
        amount.setInputType(
            InputType.TYPE_CLASS_NUMBER |
            InputType.TYPE_NUMBER_FLAG_DECIMAL);
        box.addView(amount);

        final EditText date = new EditText(this);
        date.setHint("التاريخ YYYY-MM-DD");
        date.setText(new SimpleDateFormat("yyyy-MM-dd")
            .format(new Date()));
        box.addView(date);

        final EditText note = new EditText(this);
        note.setHint("ملاحظات أو وصف العملية");
        box.addView(note);

        new AlertDialog.Builder(this)
            .setTitle(income ? "تسجيل مساهمة جديدة" :
                              "تسجيل مصروف جديد")
            .setView(box)
            .setPositiveButton("حفظ", (d,w) -> {

                try {
                    String apt = apartment.getText().toString().trim();
                    String valueText = amount.getText().toString()
                        .replace(',', '.').trim();
                    String operationDate =
                        date.getText().toString().trim();

                    if (apt.isEmpty() || valueText.isEmpty()) {
                        Toast.makeText(this,
                            "أدخل رقم الشقة والمبلغ",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    double value = Double.parseDouble(valueText);

                    if (value <= 0 ||
                        !operationDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
                        Toast.makeText(this,
                            "تحقق من المبلغ والتاريخ",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    SimpleDateFormat sdf =
                        new SimpleDateFormat("yyyy-MM-dd");
                    sdf.setLenient(false);
                    sdf.parse(operationDate);

                    JSONObject item = new JSONObject();

                    item.put("type", income ? "IN" : "OUT");
                    item.put("apartment", apt);
                    item.put("amount", value);
                    item.put("date", operationDate);
                    item.put("note",
                        note.getText().toString().trim());

                    records.put(item);
                    saveRecords();

                    updateBalance();

                    Toast.makeText(this,
                        "تم حفظ العملية بنجاح",
                        Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    Toast.makeText(this,
                        "بيانات غير صحيحة",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("إلغاء",null)
            .show();
    }

    double getTotal(boolean income) {

        double total = income ? oldIncome : oldExpenses;

        for (int i=0; i<records.length(); i++) {
            try {
                JSONObject item = records.getJSONObject(i);

                if (item.getString("type").equals(
                    income ? "IN" : "OUT")) {
                    total += item.getDouble("amount");
                }

            } catch (Exception e) {}
        }

        return total;
    }

    double getYearTotal(String year, boolean income) {

        double total = 0;

        for (int i=0; i<records.length(); i++) {
            try {
                JSONObject item = records.getJSONObject(i);

                if (item.getString("date").startsWith(year) &&
                    item.getString("type").equals(
                        income ? "IN" : "OUT")) {

                    total += item.getDouble("amount");
                }

            } catch (Exception e) {}
        }

        return total;
    }

    void updateBalance() {

        double in = getTotal(true);
        double out = getTotal(false);

        balance.setText("الرصيد المتبقي\n" +
            format.format(in-out) + " DH");

        contributions.setText("مجموع المساهمات\n" +
            format.format(in) + " DH");

        expenses.setText("مجموع المصاريف\n" +
            format.format(out) + " DH");
    }

    void showYearDialog() {

        final EditText year = new EditText(this);
        year.setInputType(InputType.TYPE_CLASS_NUMBER);
        year.setText(String.valueOf(selectedYear));
        year.setHint("السنة");

        new AlertDialog.Builder(this)
            .setTitle("اختيار السنة")
            .setMessage("أدخل السنة التي تريد الاطلاع على عملياتها")
            .setView(year)
            .setPositiveButton("عرض", (d,w) -> {

                try {
                    int y = Integer.parseInt(
                        year.getText().toString().trim());

                    if (y < 2000 || y > 2100) return;

                    selectedYear = y;
                    String selected = String.valueOf(y);

                    double in = getYearTotal(selected,true);
                    double out = getYearTotal(selected,false);

                    new AlertDialog.Builder(this)
                        .setTitle("الحصيلة السنوية " + selected)
                        .setMessage(
                            "مجموع المساهمات: " +
                            format.format(in) + " DH\n\n" +
                            "مجموع المصاريف: " +
                            format.format(out) + " DH\n\n" +
                            "الرصيد السنوي: " +
                            format.format(in-out) + " DH")
                        .setPositiveButton("عرض العمليات",
                            (a,b) -> showRecords(selected))
                        .setNegativeButton("إغلاق",null)
                        .show();

                } catch (Exception e) {
                    Toast.makeText(this,
                        "السنة غير صحيحة",
                        Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("إلغاء",null)
            .show();
    }

    void showRecords(String year) {

        StringBuilder list = new StringBuilder();

        for (int i=records.length()-1; i>=0; i--) {
            try {
                JSONObject item = records.getJSONObject(i);

                String date = item.getString("date");

                if (!year.isEmpty() &&
                    !date.startsWith(year)) continue;

                String type = item.getString("type");
                String apt = item.getString("apartment");

                list.append("\n--------------------\n");
                list.append(type.equals("IN") ?
                    "مساهمة" : "مصروف");
                list.append("\nالشقة: ").append(apt);
                list.append("\nالمبلغ: ")
                    .append(format.format(item.getDouble("amount")))
                    .append(" DH");
                list.append("\nالتاريخ: ").append(date);
                list.append("\nالملاحظات: ")
                    .append(item.optString("note",""));

            } catch (Exception e) {}
        }

        if (list.length()==0) {
            list.append("لا توجد عمليات مسجلة");
        }

        ScrollView scroll = new ScrollView(this);
        TextView content = new TextView(this);

        content.setText(list.toString());
        content.setTextSize(16);
        content.setPadding(20,20,20,20);
        content.setTextColor(Color.DKGRAY);

        scroll.addView(content);

        new AlertDialog.Builder(this)
            .setTitle(year.isEmpty() ?
                "جميع العمليات" : "عمليات سنة " + year)
            .setView(scroll)
            .setPositiveButton("إغلاق",null)
            .show();
    }

    void addSpace() {
        View space = new View(this);
        layout.addView(space,
            new LinearLayout.LayoutParams(1,20));
    }
}
