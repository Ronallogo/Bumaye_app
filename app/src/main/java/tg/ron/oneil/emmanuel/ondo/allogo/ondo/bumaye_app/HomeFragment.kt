package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.collection.floatIntMapOf


class HomeFragment : Fragment() {



    private  lateinit    var pc_chemise  : TextView
    private lateinit   var pc_pant : TextView
    private lateinit  var pc_jupe : TextView

    private lateinit  var totalClient : TextView

    private  lateinit  var clientEnRegle : TextView

    private lateinit   var clientEnDette : TextView

    private lateinit  var montantRecu : TextView
    private lateinit  var montantNonRecu :  TextView
    private lateinit  var montantTotal :  TextView




    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        val view = inflater.inflate(R.layout.fragment_home, container, false)
        pc_chemise   = view.findViewById(R.id.pc_chemise)
       pc_pant  = view.findViewById(R.id.pc_pant)
        pc_jupe =  view.findViewById(R.id.pc_jupe)
        totalClient  = view.findViewById(R.id.total_clients)
        clientEnRegle  = view.findViewById(R.id.clients_paid)
         clientEnDette  = view.findViewById(R.id.clients_debt)
         montantRecu  = view.findViewById(R.id.paid_amount)
         montantNonRecu = view.findViewById(R.id.pending_amount)
       montantTotal = view.findViewById(R.id.total_revenue)


        ClientService.calculateAllStats()


         totalClient.text = ClientService.getTotalClient().toString()
         clientEnDette.text = ClientService.getClientEnDette().toString()
         clientEnRegle.text = ClientService.getClientEnRegle().toString()


         montantTotal.text = ClientService.getMontantTotal().toString()
         montantRecu.text = ClientService.getMontantRecu().toString()
         montantNonRecu.text = ClientService.getMontantNonRecu().toString()

        pc_jupe.text = ClientService.getPcJupe().toString()
        pc_pant.text = ClientService.getPcPant().toString()
        pc_chemise.text = ClientService.getPcChemise().toString()




        return view
    }


}