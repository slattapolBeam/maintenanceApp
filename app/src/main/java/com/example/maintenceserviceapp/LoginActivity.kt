package com.example.maintenceserviceapp // กำหนดชื่อแพ็กเกจ

import android.content.Intent // นำเข้า Intent สำหรับเปลี่ยนหน้าจอ
import android.os.Bundle // นำเข้า Bundle
import android.widget.* // นำเข้าคอมโพเนนต์ UI ทั้งหมด
import androidx.appcompat.app.AppCompatActivity // นำเข้าคลาสพื้นฐาน Activity
import com.example.maintenceserviceapp.R // นำเข้าคลาส R
import com.google.firebase.auth.FirebaseAuth // นำเข้า Firebase Auth สำหรับระบุตัวตน
import com.google.firebase.firestore.FirebaseFirestore // นำเข้า Firestore สำหรับฐานข้อมูล

// หน้าจอสำหรับการเข้าสู่ระบบและสมัครสมาชิก
class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // เรียกฟังก์ชันพื้นฐาน
        setContentView(R.layout.activity_login) // กำหนด Layout หน้า Login

        // สร้างอินสแตนซ์สำหรับใช้งาน Firebase Authentication
        val auth = FirebaseAuth.getInstance()
        // สร้างอินสแตนซ์สำหรับใช้งาน Cloud Firestore
        val db = FirebaseFirestore.getInstance()

        // เชื่อมโยง UI จาก XML เข้ากับตัวแปรใน Kotlin
        val etEmail = findViewById<EditText>(R.id.etEmail) // ช่องกรอกอีเมล
        val etPassword = findViewById<EditText>(R.id.etPassword) // ช่องกรอกรหัสผ่าน
        val rbAdmin = findViewById<RadioButton>(R.id.rbAdmin) // ตัวเลือกประเภท Admin

        // --- ตั้งค่าปุ่มสมัครสมาชิก ---
        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            val email = etEmail.text.toString() // รับอีเมล
            val pass = etPassword.text.toString() // รับรหัสผ่าน
            // กำหนดสิทธิ์ผู้ใช้ ถ้าเลือก RadioButton Admin จะเป็น "admin" มิฉะนั้นเป็น "user"
            val role = if (rbAdmin.isChecked) "admin" else "user"

            // ตรวจสอบว่ากรอกข้อมูลครบถ้วนหรือไม่
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "กรุณากรอก Email และ Password ให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener // จบการทำงานในบล็อกนี้ทันที
            }

            // ใช้ Firebase Auth สร้างผู้ใช้ใหม่ด้วยอีเมลและรหัสผ่าน
            auth.createUserWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    // เมื่อสมัครสำเร็จ ให้บันทึกข้อมูลสิทธิ์ (Role) ลงใน Firestore
                    db.collection("users").document(result.user!!.uid).set(mapOf("role" to role))
                    Toast.makeText(this, "สมัครสำเร็จ!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { exception ->
                    // ถ้าล้มเหลว ให้แสดงข้อความแจ้งเตือนความผิดพลาด
                    Toast.makeText(this, "สมัครล้มเหลว: ${exception.message}", Toast.LENGTH_LONG).show()
                }
        }

        // --- ตั้งค่าปุ่มเข้าสู่ระบบ ---
        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            val email = etEmail.text.toString()
            val pass = etPassword.text.toString()

            // ตรวจสอบความว่างเปล่า
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "กรุณากรอก Email และ Password ให้ครบ", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ใช้ Firebase Auth ในการล็อกอิน
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { result ->
                    // เมื่อล็อกอินผ่าน ให้ไปเช็คสิทธิ์ (Role) จาก Firestore
                    db.collection("users").document(result.user!!.uid).get()
                        .addOnSuccessListener { doc ->
                            val role = doc.getString("role")

                            if (role == "admin") {
                                startActivity(Intent(this, AdminActivity::class.java))
                            } else {
                                startActivity(Intent(this, UserActivity::class.java))
                            }
                            finish()
                        }
                        .addOnFailureListener { exception ->
                            Toast.makeText(this, "ไม่สามารถดึงข้อมูลผู้ใช้ได้: ${exception.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .addOnFailureListener { exception ->
                    // แจ้งเตือนเมื่อข้อมูลล็อกอินไม่ถูกต้อง
                    Toast.makeText(this, "รหัสผ่านผิด หรือไม่มีบัญชีนี้!", Toast.LENGTH_LONG).show()
                }
        }
    }
}
