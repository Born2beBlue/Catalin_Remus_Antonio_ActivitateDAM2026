package com.example.seminar4;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.seminar4.R;

public class ActivitateAdaugare extends AppCompatActivity {

    private final String[] sisteme = {"Windows 11", "Windows 10", "Linux", "macOS"};
    private Computer deModificat = null;
    private AppDataBase db;

    protected int getLayoutId() {
        return R.layout.activity_main_s4;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(getLayoutId());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left, s.top, s.right, s.bottom);
            return insets;
        });

        db = AppDataBase.getInstance(this);

        Spinner spOs = findViewById(R.id.sp_os);
        spOs.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, sisteme));

        deModificat = IntentCompat.getParcelableExtra(getIntent(), "computer", Computer.class);
        if (deModificat != null) {
            prefileaza(deModificat);
        }
    }

    private void prefileaza(Computer pc) {
        ((EditText) findViewById(R.id.et_marca)).setText(pc.getMarca());
        ((EditText) findViewById(R.id.et_pret)).setText(String.valueOf(pc.getPret()));
        ((CompoundButton) findViewById(R.id.cb_ssd)).setChecked(pc.isAreSsd());
        ((RatingBar) findViewById(R.id.rb_rating)).setRating(pc.getRating());
        ((CompoundButton) findViewById(R.id.sw_placa_video)).setChecked(pc.isPlacaVideoDedicata());

        for (int i = 0; i < sisteme.length; i++) {
            if (sisteme[i].equals(pc.getSistemOperare())) {
                ((Spinner) findViewById(R.id.sp_os)).setSelection(i);
            }
        }

        RadioGroup rgTip = findViewById(R.id.rg_tip);
        if ("Desktop".equals(pc.getTip())) {
            rgTip.check(R.id.rb_desktop);
        } else {
            for (int i = 0; i < rgTip.getChildCount(); i++) {
                View c = rgTip.getChildAt(i);
                if (c instanceof RadioButton && c.getId() != R.id.rb_desktop) {
                    rgTip.check(c.getId());
                }
            }
        }
    }

    public void salveaza(View view) {
        EditText etMarca = findViewById(R.id.et_marca);
        EditText etPret = findViewById(R.id.et_pret);
        CompoundButton cbSsd = findViewById(R.id.cb_ssd);
        RadioGroup rgTip = findViewById(R.id.rg_tip);
        Spinner spOs = findViewById(R.id.sp_os);
        RatingBar rbRating = findViewById(R.id.rb_rating);
        CompoundButton swPlaca = findViewById(R.id.sw_placa_video);

        String marca = etMarca.getText().toString().trim();
        if (marca.isEmpty()) {
            etMarca.setError("Introdu marca");
            return;
        }
        double pret;
        try {
            pret = Double.parseDouble(etPret.getText().toString());
        } catch (NumberFormatException e) {
            etPret.setError("Introdu un preț valid");
            return;
        }

        String tip = rgTip.getCheckedRadioButtonId() == R.id.rb_desktop ? "Desktop" : "Laptop";

        Computer pc = new Computer(marca, pret, cbSsd.isChecked(), tip,
                spOs.getSelectedItem().toString(), rbRating.getRating(),
                swPlaca.isChecked());

        if (deModificat != null) {
            pc.setId(deModificat.getId());
            db.computerDao().update(pc);
        } else {
            long idNou = db.computerDao().insert(pc);
            pc.setId((int) idNou);
        }

        Intent it = new Intent();
        it.putExtra("computer", pc);
        setResult(RESULT_OK, it);
        finish();
    }
}