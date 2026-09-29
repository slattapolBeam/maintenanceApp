package com.example.maintenceserviceapp // กำหนดชื่อแพ็กเกจ

import android.content.Intent
import android.os.Bundle // นำเข้า Bundle
import android.widget.* // นำเข้า Widget ทั้งหมด (ArrayAdapter, ListView, Toast)
import androidx.appcompat.app.AlertDialog // นำเข้า AlertDialog สำหรับกล่องยืนยัน
import androidx.appcompat.app.AppCompatActivity // นำเข้าคลาสพื้นฐาน Activity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore // นำเข้า Firestore

// หน้าจอสำหรับผู้ดูแลระบบ: ดูรายการ แก้สถานะ และลบรายการแจ้งซ่อม
class AdminActivity : AppCompatActivity() {

    // ประกาศตัวแปรระดับคลาส เพื่อให้ฟังก์ชัน loadIssues() เข้าถึงได้ทุกที่
    private lateinit var db: FirebaseFirestore
    private lateinit var listView: ListView
    private lateinit var adapter: ArrayAdapter<String>
    private val issueList = ArrayList<String>()           // เก็บข้อความที่แสดงใน ListView
    private val issueModelList = ArrayList<IssueModel>()  // เก็บ Object พร้อม id สำหรับ Update/Delete

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState) // เรียกฟังก์ชันพื้นฐาน
        setContentView(R.layout.activity_admin) // กำหนด Layout หน้าจอ Admin

        // เชื่อมโยงตัวแปรกับ View ใน XML
        listView = findViewById(R.id.listViewIssues)
        db = FirebaseFirestore.getInstance()

        // สร้าง Adapter โดยโยง issueList เข้ากับ ListView (simple_list_item_1 = layout พื้นฐาน)
        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, issueList)
        listView.adapter = adapter

        // (Read) โหลดข้อมูลครั้งแรกทันทีที่เปิดหน้า Admin
        loadIssues()

        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        // (Update) แตะรายการ → แสดง Dialog ถามเปลี่ยนสถานะ
        listView.setOnItemClickListener { _, _, position, _ ->
            val issue = issueModelList[position] // ดึง IssueModel ที่ผู้ใช้แตะ

            // กำหนดสถานะใหม่: สลับกันระหว่าง "รอซ่อม" ↔ "ซ่อมเสร็จ"
            val newStatus = if (issue.status == "ซ่อมเสร็จ") "รอซ่อม" else "ซ่อมเสร็จ"

            // แสดง AlertDialog ให้ Admin ยืนยันก่อนเปลี่ยนสถานะ
            AlertDialog.Builder(this)
                .setTitle("เปลี่ยนสถานะ")
                .setMessage("เปลี่ยนสถานะเป็น \"$newStatus\" ?")
                .setPositiveButton("ยืนยัน") { _, _ ->
                    // (Update) อัปเดตเฉพาะฟิลด์ status โดยใช้ document ID ที่เก็บไว้
                    db.collection("issues").document(issue.id)
                        .update("status", newStatus)
                        .addOnSuccessListener {
                            Toast.makeText(this, "อัปเดตสถานะแล้ว", Toast.LENGTH_SHORT).show()
                            loadIssues() // โหลดข้อมูลใหม่เพื่อให้ ListView อัปเดต
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .setNegativeButton("ยกเลิก", null) // ปิด Dialog โดยไม่ทำอะไร
                .show()
        }

        // (Delete) กดค้างรายการ → แสดง Dialog ถามยืนยันลบ
        listView.setOnItemLongClickListener { _, _, position, _ ->
            val issue = issueModelList[position] // ดึง IssueModel ที่ผู้ใช้กดค้าง

            // แสดง AlertDialog ให้ Admin ยืนยันก่อนลบ
            AlertDialog.Builder(this)
                .setTitle("ลบรายการ")
                .setMessage("ต้องการลบ \"${issue.detail}\" ?")
                .setPositiveButton("ลบ") { _, _ ->
                    // (Delete) ลบ Document ออกจาก Firestore โดยใช้ document ID
                    db.collection("issues").document(issue.id)
                        .delete()
                        .addOnSuccessListener {
                            Toast.makeText(this, "ลบรายการแล้ว", Toast.LENGTH_SHORT).show()
                            loadIssues() // โหลดข้อมูลใหม่หลังลบสำเร็จ
                        }
                        .addOnFailureListener { e ->
                            Toast.makeText(this, "เกิดข้อผิดพลาด: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                }
                .setNegativeButton("ยกเลิก", null) // ปิด Dialog โดยไม่ทำอะไร
                .show()

            true // คืนค่า true เพื่อบอกว่าจัดการ LongClick แล้ว (ป้องกัน Click ทำงานซ้อน)
        }
    }

    // (Read) ฟังก์ชันโหลดข้อมูลจาก Firestore — แยกออกมาเพื่อเรียกซ้ำได้หลัง Update/Delete
    private fun loadIssues() {
        db.collection("issues").get()
            .addOnSuccessListener { result ->
                issueList.clear()       // ล้างรายการข้อความเดิมก่อน เพื่อป้องกันข้อมูลซ้ำ
                issueModelList.clear()  // ล้าง Object เดิมด้วย

                for (document in result) {
                    // (Read) แปลง Document เป็น IssueModel
                    val issue = document.toObject(IssueModel::class.java)
                    // เก็บ document ID ไว้ใน Object เพื่อใช้ตอน Update และ Delete
                    issue.id = document.id

                    issueModelList.add(issue) // เก็บ Object ไว้ใช้ใน click listener
                    // แสดงข้อความในรูปแบบ "[สถานะ] รายละเอียด"
                    issueList.add("[${issue.status}] ${issue.detail}")
                }

                adapter.notifyDataSetChanged() // แจ้ง Adapter ให้รีเฟรช ListView
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "โหลดข้อมูลไม่สำเร็จ: ${e.message}", Toast.LENGTH_LONG).show()
            }
    }
}
