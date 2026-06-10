package com.example.af;

import android.app.AlertDialog;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

// ADAPTER RESPONSÁVEL POR MOSTRAR OS LOCAIS SALVOS NO FIREBASE
// E PERMITIR EDITAR OU EXCLUIR
public class SalvosAdapter extends RecyclerView.Adapter<SalvosAdapter.Holder> {

    // Lista de locais salvos vindos do Firebase
    List<LocalSalvo> lista;

    // Instância do Firebase para operações (update/delete)
    FirebaseFirestore db;

    // Construtor: recebe lista e banco de dados
    public SalvosAdapter(List<LocalSalvo> lista, FirebaseFirestore db) {
        this.lista = lista;
        this.db = db;
    }

    // =========================================================
    // VIEW HOLDER: representa cada item da lista
    // =========================================================
    class Holder extends RecyclerView.ViewHolder {

        // Texto que mostra informações do local
        TextView txt;

        public Holder(android.view.View v) {
            super(v);

            // Liga o TextView do layout padrão simples
            txt = v.findViewById(android.R.id.text1);
        }
    }

    @Override
    public Holder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {

        // Infla (cria) o layout de cada item da lista
        android.view.View view =
                android.view.LayoutInflater.from(parent.getContext())
                        .inflate(android.R.layout.simple_list_item_1, parent, false);

        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder h, int position) {

        // Pega o item atual da lista
        LocalSalvo l = lista.get(position);

        // Mostra informações do local na tela
        h.txt.setText(
                "Nome: " + l.nome + "\n" +
                        "Categoria: " + l.categoria + "\n" +
                        "Obs: " + l.observacao
        );

        // =====================================================
        // CLIQUE CURTO → EDITAR LOCAL
        // =====================================================
        h.itemView.setOnClickListener(v -> {

            // Campo de texto para editar observação
            EditText input = new EditText(v.getContext());

            // Preenche com valor atual
            input.setText(l.observacao);

            // Cria caixa de diálogo
            new AlertDialog.Builder(v.getContext())
                    .setTitle("Editar observação")
                    .setMessage("Altere a observação do local")
                    .setView(input)
                    .setPositiveButton("Atualizar", (d, w) -> {

                        // Atualiza campo no objeto
                        l.observacao = input.getText().toString();

                        // Atualiza no Firebase usando o ID do documento
                        db.collection("locais")
                                .document(l.id)
                                .set(l);

                        // Mensagem de confirmação
                        Toast.makeText(v.getContext(),
                                "Local atualizado!",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });

        // =====================================================
        // CLIQUE LONGO → EXCLUIR LOCAL
        // =====================================================
        h.itemView.setOnLongClickListener(v -> {

            // Remove o documento do Firebase usando ID
            db.collection("locais")
                    .document(l.id)
                    .delete();

            // Mensagem de confirmação
            Toast.makeText(v.getContext(),
                    "Local removido!",
                    Toast.LENGTH_SHORT).show();

            return true;
        });
    }

    @Override
    public int getItemCount() {

        // Retorna quantidade de itens da lista
        return lista.size();
    }
}