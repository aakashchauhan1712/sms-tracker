package com.example.smstracker

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.smstracker.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: SmsAdapter

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val readGranted = grants[Manifest.permission.READ_SMS] == true
        if (readGranted) {
            loadInboxMessages()
        } else {
            Toast.makeText(this, getString(R.string.permission_required), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = SmsAdapter(emptyList())
        binding.recyclerSms.layoutManager = LinearLayoutManager(this)
        binding.recyclerSms.adapter = adapter

        binding.buttonRefresh.setOnClickListener {
            checkPermissionsAndLoad()
        }

        checkPermissionsAndLoad()
    }

    private fun checkPermissionsAndLoad() {
        val readGranted = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED

        if (readGranted) {
            loadInboxMessages()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_SMS,
                    Manifest.permission.RECEIVE_SMS
                )
            )
        }
    }

    private fun loadInboxMessages() {
        val list = mutableListOf<SmsMessageItem>()
        val uri = Uri.parse("content://sms/inbox")
        val projection = arrayOf("_id", "address", "body", "date")

        contentResolver.query(uri, projection, null, null, "date DESC")?.use { cursor ->
            val idIdx = cursor.getColumnIndex("_id")
            val addrIdx = cursor.getColumnIndex("address")
            val bodyIdx = cursor.getColumnIndex("body")
            val dateIdx = cursor.getColumnIndex("date")

            while (cursor.moveToNext()) {
                val id = if (idIdx >= 0) cursor.getString(idIdx) ?: "" else ""
                val sender = if (addrIdx >= 0) cursor.getString(addrIdx) ?: "Unknown" else "Unknown"
                val body = if (bodyIdx >= 0) cursor.getString(bodyIdx) ?: "" else ""
                val timestamp = if (dateIdx >= 0) cursor.getLong(dateIdx) else 0L
                list.add(SmsMessageItem(id, sender, body, timestamp))
            }
        }

        adapter.updateList(list)
        binding.textCount.text = getString(R.string.message_count, list.size)
    }
}
