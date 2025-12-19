package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.media.Image
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment


class MainActivity : AppCompatActivity() {

    private lateinit var  home_menu_btn  : ImageView
    private lateinit var  list_client_menu_btn : ImageView
    private lateinit var register_client_menu_client : ImageView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        home_menu_btn = findViewById(R.id.home_menu_btn)
        list_client_menu_btn = findViewById(R.id.list_client_menu_btn)
        register_client_menu_client = findViewById(R.id.register_client_menu_client)
       // payment_menu_btn = findViewById(R.id.)

        if (savedInstanceState == null) {
            selectMenu(home_menu_btn)
            loadFragment(HomeFragment())
        }

        home_menu_btn.setOnClickListener {
            selectMenu(home_menu_btn)
            loadFragment(HomeFragment())
        }

        list_client_menu_btn.setOnClickListener {

            selectMenu(list_client_menu_btn)
            loadFragment(ListClientFragment())
        }

        register_client_menu_client.setOnClickListener {
            selectMenu(register_client_menu_client)
            loadFragment(RegisterClientFragment())
        }



    }

    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
    }


    private fun selectMenu(MenuBtn: ImageView) {
        listOf(
            home_menu_btn ,
            list_client_menu_btn ,
            register_client_menu_client

        ).forEach {
            it.isSelected = false
        }
        MenuBtn.isSelected = true
    }


}