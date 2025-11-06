package com.fathir.posttt

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.*
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.net.toUri
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val posts = mutableListOf<Post>()
    private lateinit var adapter: PostAdapter
    private lateinit var recyclerView: RecyclerView

    private lateinit var pickImageLauncher: ActivityResultLauncher<Intent>
    private var selectedImageUri: Uri? = null
    private var currentDialogImageView: ImageView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerView = findViewById(R.id.feedRecyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)


        val stories = listOf(
            Story("fthrr_20", R.drawable.saya),
            Story("juliaprt7", R.drawable.julee),
            Story("barcelonafc", R.drawable.barcelona),
            Story("immftiuad", R.drawable.imm),
            Story("intandewihapsarii", R.drawable.mba_indri),
            Story("hmifuad", R.drawable.hmif),
            Story("jefrinichol", R.drawable.jefrinichol),
            Story("yorsyd", R.drawable.mas_yoga),
            Story("uadreceh", R.drawable.uadreceh)
        )


        posts.addAll(
            listOf(
                Post("fthrr_20", R.drawable.post1, "fist experience"),
                Post("Barcelona", R.drawable.barca, "Membantai yang katanya king"),
                Post("fthrr_20", R.drawable.post2, "tor monitoor ketuaa"),
                Post("fthrr_20", R.drawable.post3, "info ketinggian selanjutnya ketuaaa")
            )
        )

        adapter = PostAdapter(
            stories,
            posts,
            onEditClick = { post -> showEditPostDialog(post) },
            onDeleteClick = { post -> deletePost(post) }
        )

        recyclerView.adapter = adapter


        pickImageLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK && result.data != null) {
                selectedImageUri = result.data!!.data
                currentDialogImageView?.setImageURI(selectedImageUri)
            }
        }


        val fabAddPost = findViewById<FloatingActionButton>(R.id.fabAddPost)
        fabAddPost.setOnClickListener {
            showAddPostDialog()
        }
    }

    private fun showAddPostDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val btnSelectImage = dialogView.findViewById<Button>(R.id.btnSelectImage)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSavePost)

        selectedImageUri = null
        currentDialogImageView = ivPreview

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        btnSave.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val caption = etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Mohon semua data di lengkapin dulu!!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            posts.add(0, Post(username, selectedImageUri!!, caption))
            adapter.notifyItemInserted(1)
            recyclerView.scrollToPosition(0)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun showEditPostDialog(post: Post) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_post, null)
        val etUsername = dialogView.findViewById<EditText>(R.id.etUsername)
        val etCaption = dialogView.findViewById<EditText>(R.id.etCaption)
        val btnSelectImage = dialogView.findViewById<Button>(R.id.btnSelectImage)
        val ivPreview = dialogView.findViewById<ImageView>(R.id.ivPreview)
        val btnSave = dialogView.findViewById<Button>(R.id.btnSavePost)

        etUsername.setText(post.username)
        etCaption.setText(post.caption)

        if (post.image is Int) {
            ivPreview.setImageResource(post.image as Int)
        } else if (post.image is String) {
            ivPreview.setImageURI((post.image as String).toUri())
        } else if (post.image is Uri) {
            ivPreview.setImageURI(post.image as Uri)
        }

        selectedImageUri = null
        currentDialogImageView = ivPreview

        val dialog = AlertDialog.Builder(this)
            .setTitle("Edit Postingan")
            .setView(dialogView)
            .create()

        btnSelectImage.setOnClickListener {
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            pickImageLauncher.launch(intent)
        }

        btnSave.text = "Simpan"
        btnSave.setOnClickListener {
            val newUsername = etUsername.text.toString().trim()
            val newCaption = etCaption.text.toString().trim()

            if (newUsername.isEmpty() || newCaption.isEmpty()) {
                Toast.makeText(this, "Mohon semua data di lengkapin dulu!!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val position = posts.indexOf(post)
            if (position != -1) {
                post.username = newUsername
                post.caption = newCaption
                selectedImageUri?.let { post.image = it }
                adapter.notifyItemChanged(position + 1)
                Toast.makeText(this, "Postingan sudah diupdate!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun deletePost(post: Post) {
        val index = posts.indexOf(post)
        if (index != -1) {
            posts.removeAt(index)
            adapter.notifyItemRemoved(index + 1)
            Toast.makeText(this, "Postingan dihapus", Toast.LENGTH_SHORT).show()
        }
    }
}
