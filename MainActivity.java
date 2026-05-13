package com.example.ac2;

import android.os.Bundle;
import android.text.*;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.*;
import com.google.firebase.firestore.*;
import java.util.*;

public class MainActivity extends AppCompatActivity {

    EditText edtNome, edtTempo, edtIngredientes, edtBusca;
    Spinner spCategoria, spDificuldade, spFiltroCategoria;
    CheckBox chkFavorita, chkFiltroFavoritas;
    Button btnSalvar;
    ListView listReceitas;

    FirebaseFirestore db;
    ArrayList<Receita> receitas = new ArrayList<>();
    ArrayAdapter<Receita> adapter;
    Receita receitaEditando = null;

    String[] categorias = {"Selecione", "Doce", "Salgada", "Bebida", "Massa", "Sobremesa"};
    String[] dificuldades = {"Selecione", "Fácil", "Médio", "Difícil"};
    String[] filtros = {"Todas", "Doce", "Salgada", "Bebida", "Massa", "Sobremesa"};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        edtNome = findViewById(R.id.edtNome);
        edtTempo = findViewById(R.id.edtTempo);
        edtIngredientes = findViewById(R.id.edtIngredientes);
        edtBusca = findViewById(R.id.edtBusca);
        spCategoria = findViewById(R.id.spCategoria);
        spDificuldade = findViewById(R.id.spDificuldade);
        spFiltroCategoria = findViewById(R.id.spFiltroCategoria);
        chkFavorita = findViewById(R.id.chkFavorita);
        chkFiltroFavoritas = findViewById(R.id.chkFiltroFavoritas);
        btnSalvar = findViewById(R.id.btnSalvar);
        listReceitas = findViewById(R.id.listReceitas);

        db = FirebaseFirestore.getInstance();

        spCategoria.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categorias));
        spDificuldade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, dificuldades));
        spFiltroCategoria.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, filtros));

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, receitas);
        listReceitas.setAdapter(adapter);

        btnSalvar.setOnClickListener(v -> salvar());
        carregar();

        listReceitas.setOnItemClickListener((p, v, pos, id) -> {
            Receita r = receitas.get(pos);
            receitaEditando = r;

            edtNome.setText(r.getNome());
            edtTempo.setText(r.getTempoPreparo());
            edtIngredientes.setText(r.getIngredientes());
            chkFavorita.setChecked(r.isFavorita());
            spCategoria.setSelection(Arrays.asList(categorias).indexOf(r.getCategoria()));
            spDificuldade.setSelection(Arrays.asList(dificuldades).indexOf(r.getDificuldade()));
            btnSalvar.setText("Atualizar Receita");
        });

        listReceitas.setOnItemLongClickListener((p, v, pos, id) -> {
            Receita r = receitas.get(pos);
            db.collection("receitas").document(r.getId()).delete();
            Toast.makeText(this, "Receita excluída!", Toast.LENGTH_SHORT).show();
            carregar();
            return true;
        });

        spFiltroCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) { carregar(); }
            public void onNothingSelected(AdapterView<?> p) {}
        });

        chkFiltroFavoritas.setOnCheckedChangeListener((b1, c) -> carregar());

        edtBusca.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) { carregar(); }
            public void afterTextChanged(Editable e) {}
        });
    }

    void salvar() {
        String nome = edtNome.getText().toString().trim();
        String tempo = edtTempo.getText().toString().trim();
        String ingredientes = edtIngredientes.getText().toString().trim();

        if (nome.isEmpty()) { edtNome.setError("Informe o nome"); return; }
        if (spCategoria.getSelectedItemPosition() == 0) { Toast.makeText(this, "Selecione a categoria", Toast.LENGTH_SHORT).show(); return; }
        if (tempo.isEmpty()) { edtTempo.setError("Informe o tempo"); return; }
        if (ingredientes.isEmpty()) { edtIngredientes.setError("Informe os ingredientes"); return; }
        if (spDificuldade.getSelectedItemPosition() == 0) { Toast.makeText(this, "Selecione a dificuldade", Toast.LENGTH_SHORT).show(); return; }

        Receita r = new Receita(
                null,
                nome,
                spCategoria.getSelectedItem().toString(),
                tempo,
                ingredientes,
                spDificuldade.getSelectedItem().toString(),
                chkFavorita.isChecked()
        );

        if (receitaEditando == null) {
            db.collection("receitas").add(r).addOnSuccessListener(doc -> {
                r.setId(doc.getId());
                db.collection("receitas").document(doc.getId()).set(r);
                Toast.makeText(this, "Receita salva!", Toast.LENGTH_SHORT).show();
                limpar();
                carregar();
            });
        } else {
            r.setId(receitaEditando.getId());
            db.collection("receitas").document(r.getId()).set(r).addOnSuccessListener(v -> {
                Toast.makeText(this, "Receita atualizada!", Toast.LENGTH_SHORT).show();
                limpar();
                carregar();
            });
        }
    }

    void carregar() {
        db.collection("receitas").get().addOnSuccessListener(query -> {
            receitas.clear();

            String filtro = spFiltroCategoria.getSelectedItem().toString();
            String busca = edtBusca.getText().toString().toLowerCase();

            for (QueryDocumentSnapshot doc : query) {
                Receita r = doc.toObject(Receita.class);
                r.setId(doc.getId());

                boolean okCategoria = filtro.equals("Todas") || r.getCategoria().equals(filtro);
                boolean okFavorita = !chkFiltroFavoritas.isChecked() || r.isFavorita();
                boolean okBusca = r.getNome().toLowerCase().contains(busca);

                if (okCategoria && okFavorita && okBusca) receitas.add(r);
            }

            adapter.notifyDataSetChanged();
        });
    }

    void limpar() {
        edtNome.setText("");
        edtTempo.setText("");
        edtIngredientes.setText("");
        edtBusca.setText("");
        spCategoria.setSelection(0);
        spDificuldade.setSelection(0);
        chkFavorita.setChecked(false);
        receitaEditando = null;
        btnSalvar.setText("Salvar Receita");
    }
}