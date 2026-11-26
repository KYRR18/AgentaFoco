package com.osvaldo.questlife.preview

import android.app.Activity
import android.os.Bundle
import android.view.ContextThemeWrapper

class LayoutPreviewActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val name = intent.getStringExtra("layout") ?: "activity_login"
        val id = resources.getIdentifier(name, "layout", packageName)
        val ctx = ContextThemeWrapper(this, com.google.android.material.R.style.Theme_Material3_Light_NoActionBar)
        setContentView(android.view.LayoutInflater.from(ctx).inflate(id, null))
    }
}
