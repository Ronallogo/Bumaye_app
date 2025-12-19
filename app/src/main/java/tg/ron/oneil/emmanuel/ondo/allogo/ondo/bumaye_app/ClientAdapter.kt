package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageButton
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale

class ClientAdapter(context: Context, clients: List<DataClient>) :
    ArrayAdapter<DataClient>(context, 0, clients) {

    interface OnClientActionListener {
        fun onClientClick(client: DataClient, position: Int)
        fun onEditClick(client: DataClient, position: Int)
        fun onDeleteClick(client: DataClient, position: Int)
    }

    var actionListener: OnClientActionListener? = null
    private var clientsList = clients.toMutableList()
    private val numberFormat = NumberFormat.getNumberInstance(Locale.FRANCE)

    // Méthode pour mettre à jour la liste
    fun updateList(newList: List<DataClient>) {
        clientsList.clear()
        clientsList.addAll(newList)
        notifyDataSetChanged()
    }

    // Méthode pour supprimer un client
    fun removeClient(position: Int) {
        if (position in clientsList.indices) {
            clientsList.removeAt(position)
            notifyDataSetChanged()
        }
    }

    // Méthode pour mettre à jour un client
    fun updateClient(position: Int, updatedClient: DataClient) {
        if (position in clientsList.indices) {
            clientsList[position] = updatedClient
            notifyDataSetChanged()
        }
    }

    override fun getCount(): Int = clientsList.size
    override fun getItem(position: Int): DataClient? = clientsList.getOrNull(position)
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.fragment_item_client, parent, false)

        val client = getItem(position)!!

        // Récupérer les vues
        val nomComplet = view.findViewById<TextView>(R.id.nom)
        val mesure = view.findViewById<TextView>(R.id.mesure)
        val vetement = view.findViewById<TextView>(R.id.vetement)
        val montantTotal = view.findViewById<TextView>(R.id.montant_total)
        val montantRestant = view.findViewById<TextView>(R.id.montant_restant)
        val montantPaye = view.findViewById<TextView>(R.id.montant_paye)
        val dateLivraison = view.findViewById<TextView>(R.id.date_livraison)
        val dateCommande = view.findViewById<TextView>(R.id.date_commande)

        // Récupérer les boutons
        val btnEdit = view.findViewById<ImageButton>(R.id.edit_btn)
        val btnDelete = view.findViewById<ImageButton>(R.id.delete_btn)

        // Remplir les données
        nomComplet.text = "${client.nom} ${client.prenom}"
        mesure.text = setMeasure(client)
        vetement.text = client.vetement

        // Formater les montants avec séparateurs de milliers
        montantTotal.text = "${numberFormat.format(client.montantTotal)} FCFA"
        montantPaye.text = "${numberFormat.format(client.montantPaye)} FCFA"
        montantRestant.text = "${numberFormat.format(client.montantReste)} FCFA"

        dateLivraison.text = "Livraison: ${client.dateLivraison}"
        dateCommande.text = "Commande: ${client.dataCommande}"

        // Gestion des clics
        btnEdit.setOnClickListener {
            actionListener?.onEditClick(client, position)
        }

        btnDelete.setOnClickListener {
            actionListener?.onDeleteClick(client, position)
        }

        // Clic sur tout l'item
        view.setOnClickListener {
            actionListener?.onClientClick(client, position)
        }

        return view
    }

    private fun setMeasure(data: DataClient): String {
        return when (data.vetement.toLowerCase()) {
            "chemise" -> {
                "Épaule: ${data.epaule}cm, " +
                        "Poitrine: ${data.poitrine}cm, " +
                        "Manche: ${data.manche}cm, " +
                        "Longueur: ${data.longueur}cm"
            }
            "jupe" -> {
                "Longueur: ${data.longueur}cm, " +
                        "Hanche: ${data.hanche}cm, " +
                        "Ceinture: ${data.ceinture}cm, " +
                        "Bas: ${data.bas}cm"
            }
            "pantalon" -> {
                "Longueur: ${data.longueur}cm, " +
                        "Ceinture: ${data.ceinture}cm, " +
                        "Cuisse: ${data.cuisse}cm, " +
                        "Bas: ${data.bas}cm"
            }
            else -> "Mesures non spécifiées"
        }
    }
}