package com.example.maintenceserviceapp // กำหนดชื่อแพ็กเกจของไฟล์นี้

import android.content.Intent
import android.os.Bundle // นำเข้าคลาส Bundle เพื่อใช้จัดการสถานะของ Activity
import android.widget.* // นำเข้า Widget ทั้งหมด (เช่น Button, EditText, Toast)
import androidx.appcompat.app.AppCompatActivity // นำเข้า AppCompatActivity ซึ่งเป็นคลาสพื้นฐานของหน้าจอ
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore // นำเข้า Firebase Firestore สำหรับฐานข้อมูล

// หน้าจอสำหรับผู้ใช้ทั่วไป เพื่อส่งเรื่องแจ้งซ่อม
class UserActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // เรียกฟังก์ชัน onCreate ของคลาสแม่
        setContentView(R.layout.activity_user) // กำหนดไฟล์ Layout XML ที่จะแสดงผลบนหน้าจอ

        // เชื่อมโยงตัวแปร etIssue กับช่องกรอกข้อความใน XML โดยใช้ ID
        val etIssue = findViewById<EditText>(R.id.etIssue)
        // สร้างอินสแตนซ์ของ Firebase Firestore เพื่อเตรียมใช้งานฐานข้อมูล
        val db = FirebaseFirestore.getInstance()

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // กำหนดเหตุการณ์การคลิกให้กับปุ่ม Submit (ปุ่มส่งเรื่อง)
        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            // ดึงข้อความจาก EditText และตัดช่องว่างหัวท้ายออก
            val text = etIssue.text.toString().trim()

            // (Create) ตรวจสอบว่ากรอกข้อมูลหรือยัง ถ้าว่างให้หยุดทันที
            if (text.isEmpty()) {
                Toast.makeText(this, "กรุณาพิมพ์รายละเอียด", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // (Create) สร้าง IssueModel พร้อมสถานะเริ่มต้น "รอซ่อม"
            val newIssue = IssueModel(detail = text, status = "รอซ่อม")

            // (Create) บันทึกข้อมูลลงคอลเลกชัน "issues" ใน Firestore
            db.collection("issues").add(newIssue)
                .addOnSuccessListener {
                    // แสดงข้อความแจ้งเตือนเมื่อบันทึกสำเร็จ
                    Toast.makeText(this, "ส่งเรื่องแล้ว!", Toast.LENGTH_SHORT).show()
                    // ล้างช่องกรอกเพื่อให้พร้อมสำหรับการแจ้งซ่อมครั้งถัดไป
                    etIssue.text.clear()
                }
                .addOnFailureListener { e ->
                    // แสดง Error ถ้าบันทึกไม่สำเร็จ (เช่น ไม่มีอินเทอร์เน็ต)
                    Toast.makeText(this, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}
