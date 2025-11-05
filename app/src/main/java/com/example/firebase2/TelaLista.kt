package com.example.firebase2

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.setPadding
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

private val db = Firebase.firestore
private val nomes = mutableListOf<String>()
private  val infosgerais = mutableListOf<String>()


private val ids = mutableListOf<String>()
private lateinit var listView: ListView
private lateinit var adapter: ArrayAdapter<String>
class TelaLista : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_tela_lista)

        listView = findViewById(R.id.listViewFuncionarios)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, nomes)
        listView.adapter = adapter
        carregarNomes()
        listView.setOnItemLongClickListener { _, _, pos, _ ->
            confirmarExclusao(pos)
            true
        }
        listView.setOnItemClickListener { _, _, pos, _ ->
            //carregarInfos() // Load all user data
            exibirOpcoesDialog(pos) // Display all info for the selected user
        }

    }

    private fun carregarInfos() {
        db.collection("funcionarios").get()
            .addOnSuccessListener { result ->
                infosgerais.clear()
                for (doc in result) {
                    val nome = doc.getString("nome") ?: "N/A"
                    val email = doc.getString("email") ?: "N/A"
                    val cargo = doc.getString("cargo") ?: "N/A"
                    val infoCompleta = """
                        Nome: $nome
                        Email: $email
                        Cargo: $cargo
                    """.trimIndent()
                    infosgerais.add(infoCompleta)
                }

            }
    }

    private fun carregarNomes() {
        db.collection("funcionarios").get()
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
        db.collection("funcionarios").document(idDoc).delete()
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


    private fun TelaLista.exibirOpcoesDialog(pos: Int) {
        val options = arrayOf("Ver Detalhes", "Alterar")
        AlertDialog.Builder(this)
            .setTitle("Escolha uma ação")
            .setItems(options) { dialog, op ->
                when (op) {
                    0 -> {
                        carregarInfos()
                        exibirInfosUsuario(pos)
                    }

                    1 -> alterarFuncionario(pos)
                }
            }
            .show()
    }

    private fun TelaLista.exibirInfosUsuario(pos: Int) {
        if (pos < infosgerais.size) {
            val info = infosgerais[pos]
            AlertDialog.Builder(this)
                .setTitle("Detalhes do Funcionário")
                .setMessage(info)
                .setPositiveButton("Fechar", null)
                .show()
        }
    }

    private fun TelaLista.alterarFuncionario(pos: Int) {
        val idDoc = ids[pos]
        db.collection("funcionarios").document(idDoc).get().addOnSuccessListener { document ->
            if (document != null) {
                val nomeAntigo = document.getString("nome") ?: ""
                val emailAntigo = document.getString("email") ?: ""
                val cargoAntigo = document.getString("cargo") ?: ""

                val dialogView = layoutInflater.inflate(R.layout.dialog_edit_funcionario, null)
                val editName = dialogView.findViewById<EditText>(R.id.etNome)
                val editEmail = dialogView.findViewById<EditText>(R.id.etEmail)
                val editCargo = dialogView.findViewById<EditText>(R.id.etCargo)

                editName.setText(nomeAntigo)
                editEmail.setText(emailAntigo)
                editCargo.setText(cargoAntigo)

                AlertDialog.Builder(this)
                    .setTitle("Alterar Dados")
                    .setView(dialogView)
                    .setPositiveButton("Salvar") { _, _ ->
                        val novoNome = editName.text.toString()
                        val novoEmail = editEmail.text.toString()
                        val novoCargo = editCargo.text.toString()

                        val updates = mapOf(
                            "nome" to novoNome,
                            "email" to novoEmail,
                            "cargo" to novoCargo
                        )

                        db.collection("funcionarios").document(idDoc).update(updates)
                            .addOnSuccessListener {
                                nomes[pos] = novoNome
                                adapter.notifyDataSetChanged()
                                carregarInfos() // Recarrega os detalhes
                                Toast.makeText(
                                    this,
                                    "Dados alterados com sucesso",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener { e ->
                                Toast.makeText(
                                    this,
                                    "Erro ao alterar dados: ${e.message}",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                    }
                    .setNegativeButton("Cancelar", null)
                    .show()
            } else {
                Toast.makeText(this, "Funcionário não encontrado", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener { e ->
            Toast.makeText(
                this,
                "Erro ao buscar dados do funcionário: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
