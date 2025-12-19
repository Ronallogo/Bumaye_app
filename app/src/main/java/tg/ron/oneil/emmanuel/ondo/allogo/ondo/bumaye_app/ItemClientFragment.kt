package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast

class ItemClientFragment : Fragment() {
    private lateinit var btnDetlete : ImageView
    private lateinit var btnEdit : ImageView

    private lateinit var  nom : String

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view  = inflater.inflate(R.layout.fragment_item_client, container, false)

        btnEdit = view.findViewById(R.id.edit_btn)
        btnDetlete = view.findViewById(R.id.delete_btn)











        return  view
    }




}