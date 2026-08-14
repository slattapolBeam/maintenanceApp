package com.example.maintenceserviceapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class UserActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_user)

        val etIssue = findViewById<EditText>(R.id.etIssue)
        val db = FirebaseFirestore.getInstance()

        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            val text = etIssue.text.toString()
            if (text.isNotEmpty()) {
                val newIssue = IssueModel(text)

                // สั่งบันทึกลง Firebase (Write)
                db.collection("issues").add(newIssue).addOnSuccessListener {
                    Toast.makeText(this, "ส่งเรื่องแล้ว!", Toast.LENGTH_SHORT).show()
                    etIssue.text.clear()
                }
            }
        }
    }
}