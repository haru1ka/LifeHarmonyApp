// ДИАЛОГ ДОБАВЛЕНИЯ ЖЕЛАНИЯ
package com.example.lifeharmonyapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ProgressBar
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class BottomSheetAddWish(
    private val sectors: List<Sector>,
    private var targetCellId: Int = -1 // ID сектора/сферы
) : BottomSheetDialogFragment() {

    private lateinit var imageAdapter: WishImageAdapter
    private lateinit var btnSave: View
    private lateinit var etDescription: EditText
    private var selectedImageRes: Int? = null
    private var customImageUri: String? = null

    // Ресурсы... (оставил как было)
    private val educationImages = listOf(R.drawable.education1, R.drawable.education2, R.drawable.education3, R.drawable.education4, R.drawable.education5, R.drawable.education6, R.drawable.education7, R.drawable.education8, R.drawable.education9, R.drawable.education10, R.drawable.education11)
    private val travelImages = listOf(R.drawable.travel1, R.drawable.travel2, R.drawable.travel3, R.drawable.travel4, R.drawable.travel5, R.drawable.travel6, R.drawable.travel7, R.drawable.travel8, R.drawable.travel9, R.drawable.travel10, R.drawable.travel11)
    private val spiritualityImages = listOf(R.drawable.spirituality1, R.drawable.spirituality2, R.drawable.spirituality3, R.drawable.spirituality4, R.drawable.spirituality5, R.drawable.spirituality6, R.drawable.spirituality7, R.drawable.spirituality8, R.drawable.spirituality9, R.drawable.spirituality10, R.drawable.spirituality11)
    private val careerImages = listOf(R.drawable.career1, R.drawable.career2, R.drawable.career3, R.drawable.career4, R.drawable.career5, R.drawable.career7, R.drawable.career8, R.drawable.career9, R.drawable.career10, R.drawable.career11)
    private val familyImages = listOf(R.drawable.family1, R.drawable.family2, R.drawable.family3, R.drawable.family4, R.drawable.family5, R.drawable.family6, R.drawable.family7, R.drawable.family8, R.drawable.family9, R.drawable.family10, R.drawable.family11)
    private val healthImages = listOf(R.drawable.health1, R.drawable.health2, R.drawable.health3, R.drawable.health4, R.drawable.health5, R.drawable.health6, R.drawable.health7, R.drawable.health8, R.drawable.health9, R.drawable.health10, R.drawable.health11)

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
            requireContext().contentResolver.takePersistableUriPermission(uri, takeFlags)
            customImageUri = uri.toString()
            selectedImageRes = null
            imageAdapter.setCustomImage(customImageUri!!)
            btnSave.visibility = View.VISIBLE
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.bottom_sheet_add_wish, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Получаем ID, если он был передан через аргументы
        val argCellId = arguments?.getInt("cell_id") ?: -1
        if (argCellId != -1) targetCellId = argCellId

        btnSave = view.findViewById(R.id.btnSaveWish)
        etDescription = view.findViewById(R.id.etWishDescription)
        val rvImages = view.findViewById<RecyclerView>(R.id.rvImages)

        imageAdapter = WishImageAdapter(emptyList(),
            onImageSelected = { res ->
                selectedImageRes = res
                customImageUri = null
                btnSave.visibility = View.VISIBLE
            },
            onAddPhotoClicked = {
                pickMedia.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
        )
        rvImages.adapter = imageAdapter

        // Настройка сфер
        setupSphereClick(view, R.id.sphere1, educationImages)
        setupSphereClick(view, R.id.sphere2, travelImages)
        setupSphereClick(view, R.id.sphere3, spiritualityImages)
        setupSphereClick(view, R.id.sphere4, careerImages)
        setupSphereClick(view, R.id.sphere5, familyImages)
        setupSphereClick(view, R.id.sphere6, healthImages)

        view.findViewById<View>(R.id.btnClose).setOnClickListener { dismiss() }

        btnSave.setOnClickListener {
            val text = etDescription.text.toString()
            if ((selectedImageRes != null || customImageUri != null) && text.isNotEmpty()) {
                val result = Bundle().apply {
                    putInt("img", selectedImageRes ?: 0)
                    putString("custom_uri", customImageUri)
                    putString("txt", text)
                    putInt("target_cell_id", targetCellId) // ГЛАВНОЕ: передаем ID позиции
                }
                parentFragmentManager.setFragmentResult("new_wish", result)
                dismiss()
            }
        }

        // Прогресс бары (оставил как было)
        if (sectors.size >= 6) {
            val progressBars = listOf(R.id.pbArcProgress1, R.id.pbArcProgress2, R.id.pbArcProgress3, R.id.pbArcProgress4, R.id.pbArcProgress5, R.id.pbArcProgress6)
            progressBars.forEachIndexed { index, id -> view.findViewById<ProgressBar>(id)?.progress = sectors[index].score }
        }

        view.findViewById<FrameLayout>(R.id.sphere1).performClick()
    }

    private fun setupSphereClick(root: View, sphereId: Int, images: List<Int>) {
        root.findViewById<FrameLayout>(sphereId).setOnClickListener {
            imageAdapter.updateData(images)
            customImageUri = null
            imageAdapter.resetCustomImage()
            btnSave.visibility = View.GONE
            resetSpheresAlpha(root)
            it.setBackgroundResource(R.drawable.shape_sphere_selected)
        }
    }

    private fun resetSpheresAlpha(root: View) {
        val ids = listOf(R.id.sphere1, R.id.sphere2, R.id.sphere3, R.id.sphere4, R.id.sphere5, R.id.sphere6)
        ids.forEach { id -> root.findViewById<View>(id)?.background = null }
    }
}