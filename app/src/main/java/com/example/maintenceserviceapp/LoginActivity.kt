package com.example.maintenceserviceapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val rbAdmin = findViewById<RadioButton>(R.id.rbAdmin)

        // --- ปุ่มสมัครใหม่ ---
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val email = etEmail.text.toString()
            val pass = etPassword.text.toString()
            val role = if (rbAdmin.isChecked) "admin" else "user"

            // เช็คว่ากรอกครบไหม
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "กรุณากรอก Email และ Password ให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // หยุดการทำงานแค่นี้ ไม่ส่งขึ้น Firebase
            }

            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    db.collection("users").document(result.user!!.uid).set(mapOf("role" to role))
                    Toast.makeText(this, "สมัครสำเร็จ!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { exception ->
                    // แจ้งเตือนเมื่อสมัครพลาด (เช่น รหัสสั้นไป, อีเมลซ้ำ)
                    Toast.makeText(this, "สมัครล้มเหลว: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }

        // --- ปุ่มล็อกอิน ---
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text.toString()
            val pass = etPassword.text.toString()

            // เช็คว่ากรอกครบไหม
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "กรุณากรอก Email และ Password ให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    db.collection("users").document(result.user!!.uid).get().addOnSuccessListener { doc ->
                        val role = doc.getString("role")

                        if (role == "admin") {
                            startActivity(Intent(this, AdminActivity::class.java))
                        } else {
                            startActivity(Intent(this, UserActivity::class.java))
                        }
                        finish()
                    }
                }
                .addOnFailureListener { exception ->
                    // แจ้งเตือนเมื่อล็อกอินพลาด (เช่น รหัสผิด, ไม่มีอีเมลนี้)
                    Toast.makeText(this, "รหัสผ่านผิด หรือไม่มีบัญชีนี้!", Toast.LENGTH_LONG).show()
                }
        }
    }
}