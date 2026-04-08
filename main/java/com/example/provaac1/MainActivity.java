package com.example.provaac1;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText etTitulo, etDescricao, etData, etDisciplina;
    Spinner spPrioridade, spFiltroPrioridade;
    CheckBox cbConcluida;
    Button btnSalvar;
    ListView lvTarefas;
    BancoHelper databaseHelper;
    ArrayAdapter<String> adapter;
    ArrayList<String> listaTarefas;
    ArrayList<Integer> listaIds;
    int idSelecionado = -1;

    private final String[] prioridade = {"Baixa", "Média", "Alta"};
    private final String[] filtroPrioridade = {"Todos", "Baixa", "Média", "Alta"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        try {
            etTitulo = findViewById(R.id.etTitulo);
            etDescricao = findViewById(R.id.etDescricao);
            etData = findViewById(R.id.etData);
            etDisciplina = findViewById(R.id.etDisciplina);
            spPrioridade = findViewById(R.id.spPrioridade);
            spFiltroPrioridade = findViewById(R.id.spFiltroPrioridade);
            cbConcluida = findViewById(R.id.cbConcluida);
            btnSalvar = findViewById(R.id.btnSalvar);
            lvTarefas = findViewById(R.id.lvTarefas);

            NaoSeiSubirSpinnerManual();

            databaseHelper = new BancoHelper(this);

            carregarTarefas();

            btnSalvar.setOnClickListener(v -> {
                String titulo = etTitulo.getText().toString();
                String disciplina = etDisciplina.getText().toString();
                String data_entrega = etData.getText().toString();
                String prioridade = spPrioridade.getSelectedItem().toString();
                String descricao = etDescricao.getText().toString();
                String concluida = cbConcluida.isChecked() ? "Sim" : "Não";

                if (!titulo.isEmpty() && !disciplina.isEmpty() && !data_entrega.isEmpty()) {
                    if (idSelecionado == -1) {
                        long resultado = databaseHelper.inserirTarefa(titulo, disciplina, data_entrega, prioridade, descricao, concluida);
                        if (resultado != -1) {
                            Toast.makeText(this, "Tarefa salva!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Erro ao salvar!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        int resultado = databaseHelper.atualizarTarefa(idSelecionado, titulo, disciplina, data_entrega, prioridade, descricao, concluida);
                        if (resultado > 0) {
                            Toast.makeText(this, "Tarefa atualizada!", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Erro ao atualizar!", Toast.LENGTH_SHORT).show();
                        }
                    }
                    limparTudooo();
                    carregarTarefas();
                } else {
                    Toast.makeText(this, "Preencha os campos obrigatórios!", Toast.LENGTH_SHORT).show();
                }
            });

            lvTarefas.setOnItemClickListener((parent, view, position, id) -> {
                idSelecionado = listaIds.get(position);
                Cursor c = databaseHelper.listarTarefas();
                if (c.moveToPosition(position)) {
                    etTitulo.setText(c.getString(1));
                    etDisciplina.setText(c.getString(2));
                    etData.setText(c.getString(3));
                    etDescricao.setText(c.getString(5));
                    cbConcluida.setChecked(c.getString(6).equals("Sim"));
                    btnSalvar.setText("Atualizar");
                }
            });

            lvTarefas.setOnItemLongClickListener((adapterView, view1, pos, l) -> {
                int idTarefa = listaIds.get(pos);
                int deletado = databaseHelper.excluirTarefa(idTarefa);
                if (deletado > 0) {
                    Toast.makeText(this, "Tarefa excluída!", Toast.LENGTH_SHORT).show();
                    limparTudooo();
                    carregarTarefas();
                }
                return true;
            });

        } catch (Exception e) {
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void limparTudooo() {
        idSelecionado = -1;
        etTitulo.setText("");
        etDescricao.setText("");
        etData.setText("");
        etDisciplina.setText("");
        spPrioridade.setSelection(0);
        cbConcluida.setChecked(false);
        btnSalvar.setText("Salvar");
    }

    private void carregarTarefas() {
        String filtro = spFiltroPrioridade.getSelectedItem().toString();
        Cursor cursor = databaseHelper.listarTarefas();
        listaTarefas = new ArrayList<>();
        listaIds = new ArrayList<>();

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String titulo = cursor.getString(1);
                String disciplina = cursor.getString(2);
                String data_entrega = cursor.getString(3);
                String prioridade = cursor.getString(4);
                String status = cursor.getString(6);
                listaTarefas.add(titulo + "\nDisciplina: " + disciplina + " | Data: " + data_entrega + "\nPrioridade: " + prioridade + " | Status: " + status);
                listaIds.add(id);
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaTarefas);
        lvTarefas.setAdapter(adapter);
    }

    private void NaoSeiSubirSpinnerManual() {
        ArrayAdapter<String> adapterPrioridade = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, prioridade);
        adapterPrioridade.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spPrioridade.setAdapter(adapterPrioridade);

        ArrayAdapter<String> adapterFiltro = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, filtroPrioridade);
        adapterFiltro.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltroPrioridade.setAdapter(adapterFiltro);
    }

}