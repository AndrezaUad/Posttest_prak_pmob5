package com.za.posttestprakpmob5

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.za.posttestprakpmob5.adapter.PostAdapter
import com.za.posttestprakpmob5.adapter.Profile
import com.za.posttestprakpmob5.adapter.ProfileAdapter
import com.za.posttestprakpmob5.data.Post
import com.za.posttestprakpmob5.databinding.ActivityMainBinding
import com.za.posttestprakpmob5.ui.AddEditPostDialog
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var postAdapter: PostAdapter
    private lateinit var profileAdapter: ProfileAdapter
    private var currentDialog: AddEditPostDialog? = null

    // daftar profil contoh
    private val sampleProfiles = listOf(
        Profile(R.drawable.img_profil_1, "deni_01"),
        Profile(R.drawable.img_profil_2, "andri_22"),
        Profile(R.drawable.img_profil_3, "nana88"),
        Profile(R.drawable.img_profil_1, "rizky_09"),
        Profile(R.drawable.img_profil_2, "mira_12"),
        Profile(R.drawable.img_profil_3, "eka_21"),
        Profile(R.drawable.img_profil_1, "budi45"),
        Profile(R.drawable.img_profil_2, "dina_77"),
        Profile(R.drawable.img_profil_3, "yoga_88"),
        Profile(R.drawable.img_profil_1, "alisa_09"),
        Profile(R.drawable.img_profil_2, "ferdi_33"),
        Profile(R.drawable.img_profil_3, "tono77"),
        Profile(R.drawable.img_profil_1, "nisa_55")
    )

    private val posts = mutableListOf<Post>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        copyExampleImageToGallery()

        profileAdapter = ProfileAdapter(sampleProfiles)
        binding.recyclerProfiles.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = profileAdapter
        }

        postAdapter = PostAdapter(
            posts,
            onEdit = { post ->
                val dialog = AddEditPostDialog(this@MainActivity, post, sampleProfiles) { updatedPost, isEdit ->
                    if (isEdit) postAdapter.update(updatedPost)
                }
                currentDialog = dialog
                dialog.show()
            },
            onDelete = { post ->
                postAdapter.remove(post)
            }
        )

        binding.recyclerPosts.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = postAdapter
        }

        posts.add(Post(1, "demo_user", "Hello world!", R.drawable.img_profil_1))
        postAdapter.notifyDataSetChanged()

        binding.fabAdd.setOnClickListener {
            val dialog = AddEditPostDialog(this@MainActivity, null, sampleProfiles) { newPost, _ ->
                postAdapter.add(newPost)
            }
            currentDialog = dialog
            dialog.show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode == Activity.RESULT_OK &&
            requestCode == AddEditPostDialog.PICK_IMAGE_REQUEST
        ) {
            val uri = data?.data
            currentDialog?.handleImageResult(uri)
        }
    }

    @SuppressLint("ResourceType")
    private fun copyExampleImageToGallery() {
        try {
            val picturesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES)
            val targetFile = File(picturesDir, "contoh.jpg")

            if (!targetFile.exists()) {
                val inputStream = resources.openRawResource(R.drawable.contoh)
                val outputStream = FileOutputStream(targetFile)

                inputStream.copyTo(outputStream)
                inputStream.close()
                outputStream.close()

                sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(targetFile)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
