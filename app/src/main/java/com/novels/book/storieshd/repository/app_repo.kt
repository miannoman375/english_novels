package com.novels.book.storieshd.repository

import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.novels.book.storieshd.models.app_data_model
import com.novels.book.storieshd.response_class.response

class app_repo {

    private val database= FirebaseDatabase.getInstance().getReference("AppData")

    private val app_content = MutableLiveData<response<app_data_model>>()

    val app_content_ld  get() = app_content

    fun load_all_app()
    {
        app_content_ld.postValue(response.loading_clas())

        database.addListenerForSingleValueEvent( object : ValueEventListener
        {
            override fun onDataChange(snapshot: DataSnapshot) {
                val data=snapshot.getValue(app_data_model::class.java)
                app_content_ld.postValue(response.success(data))
            }

            override fun onCancelled(error: DatabaseError) {
                app_content_ld.postValue(response.error_class(error.toString()))
            }
        })
    }
}