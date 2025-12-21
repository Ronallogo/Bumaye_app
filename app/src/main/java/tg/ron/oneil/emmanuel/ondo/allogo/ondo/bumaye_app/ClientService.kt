package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app






object ClientService {

    private val clients = mutableListOf<DataClient>()

    private    var pc_chemise  : Int  =0
    private  var pc_pant : Int = 0
    private var pc_jupe : Int = 0

    private var totalClient : Int  = 0

    private  var clientEnRegle : Int = 0

    private  var clientEnDette : Int =0

    private var montantRecu : Int = 0
    private var montantNonRecu :Int = 0
    private var montantTotal : Int = 0


    private val clientsCopy = mutableListOf<DataClient>()

    fun addClient(client: DataClient) {
        clients.add(client)

    }

    fun getClients(): List<DataClient> = clients

    fun findClientByPhone(phone: String): DataClient? =
        clients.find { it.phone == phone }



    fun removeClient(client: DataClient) {
        clients.remove(client)
    }



    fun searchClientByKeyword(keyword: String): List<DataClient> {
        return clients.filter { client ->
            client.nom.contains(keyword, true) ||
            client.prenom.contains(keyword, true)

        }
    }
    fun updateClient(updatedClient: DataClient): Boolean {
        val index = clients.indexOfFirst { it.uuid== updatedClient.uuid }
        return if (index != -1) {
            clients[index] = updatedClient
            true
        } else {
            false
        }
    }



    fun deleteClient(id: String): Boolean {
        val client = clients.find { it.uuid == id }
        return if (client != null) {
            clients.remove(client)
            true
        } else {
            false
        }
    }

    private fun resetCounters() {
        pc_chemise = 0
        pc_pant = 0
        pc_jupe = 0
        totalClient = 0
        clientEnRegle = 0
        clientEnDette = 0
        montantRecu = 0
        montantNonRecu = 0
        montantTotal = 0
    }

    fun getPcChemise(): Int = pc_chemise
    fun getPcPant(): Int = pc_pant
    fun getPcJupe(): Int = pc_jupe
    fun getTotalClient(): Int = totalClient
    fun getClientEnRegle(): Int = clientEnRegle
    fun getClientEnDette(): Int = clientEnDette
    fun getMontantRecu(): Int = montantRecu
    fun getMontantNonRecu(): Int = montantNonRecu
    fun getMontantTotal(): Int = montantTotal





    fun calculateAllStats() {

        resetCounters()


        for (client in clients) {
            totalClient++


            when (client.vetement.toLowerCase()) {
                "chemise" -> pc_chemise++
                "pantalon", "pant" -> pc_pant++
                "jupe" -> pc_jupe++
            }


            if (client.montantPaye >= client.montantTotal) {
                clientEnRegle++
            } else {
                clientEnDette++
            }


            montantTotal += client.montantTotal
            montantRecu += client.montantPaye
            montantNonRecu += client.montantReste
        }
    }

}
