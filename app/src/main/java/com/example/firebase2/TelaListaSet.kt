package com.example.firebase2

import android.os.Bundle
import android.widget.AbsListView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

private val db = Firebase.firestore

private val nomes = mutableListOf<String>()

private val infogerais = mutableListOf<String>()

private  val ids = mutableListOf<String>()

private lateinit var  listView: ListView

private lateinit var adapter: ArrayAdapter<String>

class TelaListaSet : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_lista_set)
        listView = findViewById(R.id.listViewSetores)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nomes)
        listView.adapter = adapter
        carregarNomes()
        listView.setOnItemLongClickListener{ _,_,pos,_ ->
            confirmarExclusao(pos)
            true
        }
        listView.setOnItemClickListener{_,_,pos,_ ->
            exibirOpcoesDialog(pos)
        }
    }

    private fun carregarInfos(){
        db.collection("setores").get()
            .addOnSuccessListener { result ->
                infogerais.clear()
                for (doc in result) {
                    val nome = doc.getString("nome") ?: "N/A"
                    val sigla = doc.getString("sigla") ?: "N/A"
                    val descricao = doc.getString("desc") ?: "N/A"
                    val infoCompleta = """
                        Nome: $nome
                        Sigla: $sigla
                        Descrição: $descricao
                    """.trimIndent()
                    infogerais.add(infoCompleta)
                }
            }

    }

    private fun carregarNomes() {
        db.collection("setores").get()
            .addOnSuccessListener { result ->
                nomes.clear(); ids.clear()
                for (doc in result) {
                    ids.add(doc.id)
                    nomes.add(doc.getString("nome") ?: "sem nome")

                }
                adapter.notifyDataSetChanged()
                if (nomes.isEmpty()) {
                    Toast.makeText(this, "Nenhum funcionário cadastrado", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(
                    this,
                    "Erro ao buscar funcionários: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }

    }

    private fun confirmarExclusao(pos: Int) {
        val nome = nomes[pos]
        AlertDialog.Builder(this)
            .setTitle("Excluir")
            .setMessage("Excluir \"$nome\"?")
            .setPositiveButton("Sim") { _, _ ->
                excluir(pos)
            }
            .setNegativeButton("Não", null)
            .show()
    }

    private fun excluir(pos: Int) {
        val idDoc = ids[pos]
        db.collection("setores").document(idDoc).delete()
            .addOnSuccessListener {
                nomes.removeAt(pos); ids.removeAt(pos)
                adapter.notifyDataSetChanged()
                Toast.makeText(this, "Funcionário excluído com sucesso", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao excluir funcionário:${e.message}", Toast.LENGTH_SHORT)
                    .show()
            }
    }

    private fun TelaListaSet.exibirOpcoesDialog(pos: Int) {
        val options = arrayOf("Ver Detalhes", "Alterar")
        AlertDialog.Builder(this)
            .setTitle("Escolha uma ação")
            .setItems(options) { dialog, op ->
                when (op) {
                    0 -> {
                        carregarInfos()
                        exibirInfosSetores(pos)
                    }

                    1 -> alterarSetor(pos)
                }
            }
            .show()
    }

    private fun TelaListaSet.exibirInfosSetores(pos: Int){
        if (pos < infogerais.size){
            val info = infogerais[pos]
            AlertDialog.Builder(this)
                .setTitle("Informações do Setor")
                .setMessage(info)
                .setPositiveButton("Fechar", null)
                .show()
        }
    }

    private fun TelaListaSet.alterarSetor(pos: Int) {
        val idDoc = ids[pos]
        db.collection("setores").document(idDoc).get().addOnSuccessListener { document ->
            if (document != null) {
                val nomeAnt = document.getString("nome") ?: "N/A"
                val siglaAnt = document.getString("sigla") ?: "N/A"
                val descricaoAnt = document.getString("desc") ?: "N/A"

                val dialogView = layoutInflater.inflate(R.layout.dialog_edit_setor, null)
                val editNome = dialogView.findViewById<EditText>(R.id.etNomeSetor)
                val editSigla = dialogView.findViewById<EditText>(R.id.etSiglaSet)
                val editDescricao = dialogView.findViewById<EditText>(R.id.etDesc)

                editNome.setText(nomeAnt)
                editSigla.setText(siglaAnt)
                editDescricao.setText(descricaoAnt)

                AlertDialog.Builder(this)
                    .setTitle("Editar Setor")
                    .setView(dialogView)
                    .setPositiveButton("Salvar") { _, _ ->
                        val novoNome = editNome.text.toString()
                        val novaSigla = editSigla.text.toString()
                        val novaDescricao = editDescricao.text.toString()

                        val update = mapOf(
                            "nome" to novoNome,
                            "sigla" to novaSigla,
                            "desc" to novaDescricao
                        )

                        db.collection("setores").document(idDoc).update(update)
                            .addOnSuccessListener {
                                nomes[pos] = novoNome
                                adapter.notifyDataSetChanged()
                                carregarInfos()
                                Toast.makeText(
                                    this,
                                    "Setor editado com sucesso",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Erro ao editar setor: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            } else {
                Toast.makeText(this, "Setor não encontrado", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            Toast.makeText(this, "Erro ao buscar setor: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}