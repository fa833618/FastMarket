package com.fastmarket.app

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnOrder)?.setOnClickListener {
            Toast.makeText(this, "سفارش شما در سوپرمارکت شبانه ثبت شد!", Toast.LENGTH_SHORT).show()
        }
    }
}
