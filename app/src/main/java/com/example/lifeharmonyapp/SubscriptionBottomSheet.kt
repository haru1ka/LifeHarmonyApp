package com.example.lifeharmonyapp

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class SubscriptionBottomSheet(
    private val onUnlockSuccess: () -> Unit
) : BottomSheetDialogFragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val view = inflater.inflate(R.layout.bottom_sheet_subscription, container, false)

        view.findViewById<Button>(R.id.btnUnlock).setOnClickListener {
            onUnlockSuccess()
            dismiss()
        }
        return view
    }
}