package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.textfield.TextInputEditText

class ListClientFragment : Fragment(), ClientAdapter.OnClientActionListener {

    private lateinit var btnSearch: ImageButton
    private lateinit var inputSearch: TextInputEditText
    private lateinit var clientAdapter: ClientAdapter
    private lateinit var listViewClients: ListView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_list_c_lient, container, false)

        listViewClients = view.findViewById(R.id.list_client)
        btnSearch = view.findViewById(R.id.btn_search)
        inputSearch = view.findViewById(R.id.input_keyword)

        // Initialiser l'adapter
        val listClient = ClientService.getClients()
        clientAdapter = ClientAdapter(requireContext(), listClient)
        clientAdapter.actionListener = this
        listViewClients.adapter = clientAdapter

        // Gestion de la recherche
        btnSearch.setOnClickListener {
            performSearch()
        }

        return view
    }

    private fun performSearch() {
        val searchText = inputSearch.text.toString().trim()
        val filteredList = if (searchText.isEmpty()) {
            ClientService.getClients()
        } else {
            ClientService.searchClientByKeyword(searchText)
        }

        clientAdapter.updateList(filteredList)

        if (filteredList.isEmpty()) {
            Toast.makeText(
                requireContext(),
                "Aucun client trouvé pour '$searchText'",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // Implémentation de l'interface
    override fun onClientClick(client: DataClient, position: Int) {
        showClientDetails(client)
    }

    override fun onEditClick(client: DataClient, position: Int) {
        navigateToEditFragment(client, position)
    }

    override fun onDeleteClick(client: DataClient, position: Int) {
        showDeleteConfirmationDialog(client, position)
    }

    private fun showClientDetails(client: DataClient) {
        val details = """
            📋 Détails du client:
            
            👤 Nom complet: ${client.nom} ${client.prenom}
            📱 Téléphone: ${client.phone}
            👕 Vêtement: ${client.vetement}
            
            💰 Montants:
            • Total: ${client.montantTotal} FCFA
            • Payé: ${client.montantPaye} FCFA
            • Reste: ${client.montantReste} FCFA
            
            📅 Dates:
            • Commande: ${client.dataCommande}
            • Livraison: ${client.dateLivraison}
            
            📏 Mesures:
            ${getFormattedMeasures(client)}
        """.trimIndent()

        AlertDialog.Builder(requireContext())
            .setTitle("Détails du client")
            .setMessage(details)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun getFormattedMeasures(client: DataClient): String {
        return when (client.vetement.toLowerCase()) {
            "chemise" -> {
                "• Épaule: ${client.epaule}cm\n" +
                        "• Poitrine: ${client.poitrine}cm\n" +
                        "• Manche: ${client.manche}cm\n" +
                        "• Longueur: ${client.longueur}cm"
            }
            "jupe" -> {
                "• Longueur: ${client.longueur}cm\n" +
                        "• Hanche: ${client.hanche}cm\n" +
                        "• Ceinture: ${client.ceinture}cm\n" +
                        "• Bas: ${client.bas}cm"
            }
            "pantalon" -> {
                "• Longueur: ${client.longueur}cm\n" +
                        "• Ceinture: ${client.ceinture}cm\n" +
                        "• Cuisse: ${client.cuisse}cm\n" +
                        "• Bas: ${client.bas}cm"
            }
            else -> "Aucune mesure spécifiée"
        }
    }

    private fun navigateToEditFragment(client: DataClient, position: Int) {
        // Créer un bundle avec toutes les données du client
        val bundle = Bundle().apply {
            putString("uuid", client.uuid)
            putString("nom", client.nom)
            putString("prenom", client.prenom)
            putString("dateLivraison", client.dateLivraison)
            putInt("prixCommande", client.prixCommande)
            putString("dataCommande", client.dataCommande)
            putString("phone", client.phone)
            putInt("montantTotal", client.montantTotal)
            putInt("montantPaye", client.montantPaye)
            putInt("montantReste", client.montantReste)
            putInt("epaule", client.epaule)
            putInt("hanche", client.hanche)
            putInt("manche", client.manche)
            putInt("cuisse", client.cuisse)
            putInt("taille", client.taille)
            putInt("bas", client.bas)
            putInt("poitrine", client.poitrine)
            putInt("longueur", client.longueur)
            putInt("ceinture", client.ceinture)
            putString("vetement", client.vetement)
            putInt("position", position)
        }

        // Naviguer vers le fragment d'enregistrement (qui servira aussi pour l'édition)
        val editFragment = RegisterClientFragment()
        editFragment.arguments = bundle

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, editFragment)
            .addToBackStack("edit_client")
            .commit()
    }

    private fun showDeleteConfirmationDialog(client: DataClient, position: Int) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmer la suppression")
            .setMessage("Voulez-vous vraiment supprimer le client ${client.nom} ${client.prenom} ?\n\nCette action est irréversible !")
            .setPositiveButton("Supprimer") { dialog, which ->
                val isDeleted = ClientService.deleteClient(client.uuid)

                if (isDeleted) {
                    // Supprimer de l'adapter
                    clientAdapter.removeClient(position)

                    Toast.makeText(
                        requireContext(),
                        "✅ Client supprimé avec succès",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "❌ Erreur lors de la suppression",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Annuler", null)
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show()
    }

    // Rafraîchir la liste quand on revient sur le fragment
    override fun onResume() {
        super.onResume()
        clientAdapter.updateList(ClientService.getClients())
    }
}