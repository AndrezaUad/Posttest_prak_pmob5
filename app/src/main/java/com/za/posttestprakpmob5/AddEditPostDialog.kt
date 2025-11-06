package com.za.posttestprakpmob5.ui

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.widget.Toast
import com.za.posttestprakpmob5.R
import com.za.posttestprakpmob5.adapter.Profile
import com.za.posttestprakpmob5.data.Post
import com.za.posttestprakpmob5.databinding.DialogAddPostBinding

class AddEditPostDialog(
    private val activity: Activity,
    private val existing: Post?,
    private val imageOptions: List<Profile>, // masih dipakai tapi tidak ditampilkan
    private val onSave: (Post, Boolean) -> Unit
) : Dialog(activity) {

    companion object {
        const val PICK_IMAGE_REQUEST = 1001
    }

    private lateinit var binding: DialogAddPostBinding
    private var selectedImageUri: Uri? = null
    private var selectedImageRes: Int = R.drawable.contoh

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogAddPostBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window?.setLayout(
            (activity.resources.displayMetrics.widthPixels * 0.9).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        binding.ivPreview.setImageResource(R.drawable.contoh)

        existing?.let {
            binding.etUsername.setText(it.username)
            binding.etCaption.setText(it.caption)
            if (!it.imageUri.isNullOrEmpty()) {
                selectedImageUri = Uri.parse(it.imageUri)
                binding.ivPreview.setImageURI(selectedImageUri)
            } else if (it.imageRes != null) {
                binding.ivPreview.setImageResource(it.imageRes!!)
            }
        }

        binding.btnPickImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_GET_CONTENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
            }
            activity.startActivityForResult(
                Intent.createChooser(intent, "Pilih Gambar dari Galeri"),
                PICK_IMAGE_REQUEST
            )
        }

        binding.btnSave.setOnClickListener {
            val username = binding.etUsername.text.toString().trim()
            val caption = binding.etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(context, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val post = existing?.apply {
                this.username = username
                this.caption = caption
                this.imageUri = selectedImageUri?.toString()
                this.imageRes = selectedImageRes
            } ?: Post(
                id = 0,
                username = username,
                caption = caption,
                imageUri = selectedImageUri?.toString(),
                imageRes = selectedImageRes
            )

            onSave(post, existing != null)
            dismiss()
        }

        binding.btnCancel.setOnClickListener { dismiss() }
    }

    fun handleImageResult(uri: Uri?) {
        if (uri != null) {
            selectedImageUri = uri
            selectedImageRes = 0
            binding.ivPreview.setImageURI(uri)
        } else {
            Toast.makeText(context, "Gagal memuat gambar", Toast.LENGTH_SHORT).show()
        }
    }
}
