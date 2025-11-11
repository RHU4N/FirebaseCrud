package com.example.firebase2

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

private  val db by lazy {
    Firebase.firestore
}
class CadSetor : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cad_setor)

        val btnTrocarFunc = findViewById<Button>(R.id.btnFunc)
        val nomeSetor = findViewById<EditText>(R.id.edtNomeSet)
        val siglaSetor = findViewById<EditText>(R.id.edtSiglaSet)
        val descricaoSetor = findViewById<EditText>(R.id.edtDescSet)
        val btnCadastarSet = findViewById<Button>(R.id.btnCadastrarSet)
        val listaSet = findViewById<Button>(R.id.btnAbrirListaSet)

        btnTrocarFunc.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }

        listaSet.setOnClickListener {
            startActivity(Intent(this, TelaListaSet::class.java))
        }

        btnCadastarSet.setOnClickListener {
            val nome = nomeSetor.text.toString()
            val sigla = siglaSetor.text.toString()
            val desc = descricaoSetor.text.toString()
            cadSetor(nome, sigla, desc) {
                nomeSetor.text.clear()
                siglaSetor.text.clear()
                descricaoSetor.text.clear()
            }
        }

    }
    private fun cadSetor(
        nome: String,
        sigla: String,
        desc: String,
        onSucess: () -> Unit = {}
    ){
        val dados = hashMapOf(
            "nome" to nome,
            "sigla" to sigla,
            "desc" to desc
        )
        db.collection("setores")
            .add(dados)
            .addOnSuccessListener {
                Toast.makeText(this, "Setor cadastrado com sucesso!", Toast.LENGTH_SHORT).show()
                onSucess()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao cadastrar setor: ${e.message}", Toast.LENGTH_SHORT).show()
            }


    }
}