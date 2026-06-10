package com.example.af;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

// TELA RESPONSÁVEL POR MOSTRAR OS LOCAIS SALVOS NO FIREBASE
public class SalvosActivity extends AppCompatActivity {

    // RecyclerView que exibe a lista de locais salvos
    RecyclerView recycler;

    // Instância do banco de dados Firebase Firestore
    FirebaseFirestore db;

    // Lista que vai armazenar os dados vindos do Firebase
    List<LocalSalvo> lista = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        // Conecta esta Activity ao layout XML
        setContentView(R.layout.activity_salvos);

        // Liga o RecyclerView do XML ao Java
        recycler = findViewById(R.id.recyclerSalvos);

        // Define que a lista será exibida em formato vertical
        recycler.setLayoutManager(new LinearLayoutManager(this));

        // Inicializa o Firebase Firestore
        db = FirebaseFirestore.getInstance();

        // Chama função responsável por carregar os dados
        carregarLocais();
    }

    // =========================================================
    // FUNÇÃO: buscar todos os locais salvos no Firebase
    // =========================================================
    private void carregarLocais() {

        // Acessa a coleção "locais" no Firestore
        db.collection("locais")
                .get()
                .addOnSuccessListener(query -> {

                    // Limpa a lista antes de recarregar (evita duplicação)
                    lista.clear();

                    // Percorre todos os documentos retornados pelo Firebase
                    for (DocumentSnapshot doc : query) {

                        // Converte o documento em objeto Java (LocalSalvo)
                        LocalSalvo local = doc.toObject(LocalSalvo.class);

                        // Garante que não é nulo antes de usar
                        if (local != null) {

                            // Salva o ID do documento (necessário para editar/excluir)
                            local.id = doc.getId();

                            // Adiciona na lista local
                            lista.add(local);
                        }
                    }

                    // Mostra mensagem de confirmação (debug/apresentação)
                    Toast.makeText(this,
                            "Locais carregados: " + lista.size(),
                            Toast.LENGTH_SHORT).show();

                    // Cria o Adapter responsável por mostrar os dados na tela
                    SalvosAdapter adapter = new SalvosAdapter(lista, db);

                    // Conecta o Adapter ao RecyclerView
                    recycler.setAdapter(adapter);
                })
                .addOnFailureListener(e -> {

                    // Caso ocorra erro ao buscar dados no Firebase
                    Toast.makeText(this,
                            "Erro ao carregar dados",
                            Toast.LENGTH_SHORT).show();
                });
    }
}