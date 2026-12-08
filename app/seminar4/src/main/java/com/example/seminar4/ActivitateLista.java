package com.example.seminar4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class ActivitateLista extends AppCompatActivity {

    private static final int COD_MODIFICARE = 209;

    private final List<Computer> lista = new ArrayList<>();
    private ComputerAdapter adapter;
    private AppDataBase db;
    private TextView tvInfo;
    private EditText etMarca, etPretMax;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets s = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(s.left, s.top, s.right, s.bottom);
            return insets;
        });

        db = AppDataBase.getInstance(this);
        tvInfo = findViewById(R.id.tv_info);
        etMarca = findViewById(R.id.et_filtru_marca);

        ListView lv = findViewById(R.id.lv_computere);
        adapter = new ComputerAdapter(lista, getApplicationContext(), R.layout.row_computer);
        lv.setAdapter(adapter);

        incarcaToate();

        lv.setOnItemClickListener((parent, view, position, id) -> {
            Intent it = new Intent(getApplicationContext(), ActivitateAdaugare.class);
            it.putExtra("computer", lista.get(position));
            startActivityForResult(it, COD_MODIFICARE);
        });

        lv.setOnItemLongClickListener((parent, view, position, id) -> {
            db.computerDao().delete(lista.get(position));
            incarcaToate();
            Toast.makeText(this, "Computer șters", Toast.LENGTH_SHORT).show();
            return true;
        });

        findViewById(R.id.btn_toate).setOnClickListener(v -> incarcaToate());

        findViewById(R.id.btn_marca).setOnClickListener(v ->
                afiseaza(db.computerDao().getByMarca(etMarca.getText().toString().trim())));

        findViewById(R.id.btn_ssd).setOnClickListener(v ->
                afiseaza(db.computerDao().getCuSsd()));

        findViewById(R.id.btn_sterge_tot).setOnClickListener(v -> {
            db.computerDao().deleteAll();
            incarcaToate();
            Toast.makeText(this, "Tabela a fost golita", Toast.LENGTH_SHORT).show();
        });

        trimiteRezultat();
    }

    private void incarcaToate() {
        afiseaza(db.computerDao().getAll());
    }

    private void afiseaza(List<Computer> rezultat) {
        lista.clear();
        lista.addAll(rezultat);
        adapter.notifyDataSetChanged();
        tvInfo.setText("Total în BD: " + db.computerDao().count()
                + " | Afișate: " + lista.size());
        trimiteRezultat();
    }

    private void trimiteRezultat() {
        Intent it = new Intent();
        it.putParcelableArrayListExtra("lista", new ArrayList<>(db.computerDao().getAll()));
        setResult(RESULT_OK, it);
    }

    @Override
    public void finish() {
        trimiteRezultat();
        super.finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == COD_MODIFICARE && resultCode == RESULT_OK) {
            incarcaToate();
        }
    }
}