package com.example.maintenceserviceapp

import com.google.firebase.firestore.Exclude

// คลาสข้อมูลสำหรับเก็บรายละเอียดการแจ้งซ่อม
data class IssueModel(
    var detail: String = "",       // รายละเอียดการแจ้งซ่อม เช่น "ห้อง 101 แอร์พัง"
    var status: String = "รอซ่อม" // สถานะปัจจุบัน: "รอซ่อม" หรือ "ซ่อมเสร็จ"
) {
    // @get:Exclude บอก Firestore ว่าฟิลด์นี้ "ไม่ต้องบันทึก" ลง Database
    // เพราะ id คือ document ID ของ Firestore ไม่ใช่ข้อมูลภายใน Document
    @get:Exclude
    var id: String = ""
}
