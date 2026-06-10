package com.example.af;

import android.app.AlertDialog;
import android.content.Context;
import android.widget.*;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class LocalAdapter extends RecyclerView.Adapter<LocalAdapter.Holder> {

    List<LocalSalvo> lista;
    Context ctx;
    FirebaseFirestore db;

    public LocalAdapter(List<LocalSalvo> lista, Context ctx, FirebaseFirestore db) {
        this.lista = lista;
        this.ctx = ctx;
        this.db = db;
    }

    class Holder extends RecyclerView.ViewHolder {

        TextView txtNome, txtInfo;
        Button btnSalvar;

        public Holder(android.view.View itemView) {
            super(itemView);

            txtNome = itemView.findViewById(R.id.txtNome);
            txtInfo = itemView.findViewById(R.id.txtInfo);
            btnSalvar = itemView.findViewById(R.id.btnSalvar);
        }
    }

    @Override
    public Holder onCreateViewHolder(android.view.ViewGroup parent, int viewType) {

        android.view.View view =
                android.view.LayoutInflater.from(ctx)
                        .inflate(R.layout.item_local, parent, false);

        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(Holder h, int position) {

        LocalSalvo l = lista.get(position);

        // mostra dados do local
        h.txtNome.setText(l.nome);
        h.txtInfo.setText(l.categoria);

        // botão salvar
        h.btnSalvar.setOnClickListener(v -> {

            EditText input = new EditText(ctx);

            new AlertDialog.Builder(ctx)
                    .setTitle("Adicionar observação")
                    .setMessage("Escreva algo sobre este local")
                    .setView(input)
                    .setPositiveButton("Salvar", (d, w) -> {

                        // pega texto digitado
                        l.observacao = input.getText().toString();

                        // salva no Firebase
                        db.collection("locais").add(l);

                        Toast.makeText(ctx,
                                "Salvo com sucesso!",
                                Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancelar", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }
}