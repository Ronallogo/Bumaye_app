package tg.ron.oneil.emmanuel.ondo.allogo.ondo.bumaye_app






object ClientService {

    private val clients = mutableListOf<DataClient>()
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

}
