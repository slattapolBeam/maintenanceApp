package com.example.maintenceserviceapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ListView
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FirebaseFirestore

class AdminActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        val listView = findViewById<ListView>(R.id.listViewIssues)
        val db = FirebaseFirestore.getInstance()
        val issueList = ArrayList<String>()
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, issueList)
        listView.adapter = adapter

        // สั่งดึงข้อมูลจาก Firebase (Read)
        db.collection("issues").get().addOnSuccessListener { result ->
            issueList.clear()
            for (document in result) {
                val issue = document.toObject(IssueModel::class.java)
                issueList.add(issue.detail) // เอาแค่ข้อความมายัดใส่ List
            }
            adapter.notifyDataSetChanged() // โชว์ขึ้นหน้าจอ
        }
    }
}