package com.hybrid.app.service

import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.repository.AnalyseRequestRepository
import com.hybrid.app.repository.ClientRepository
import com.hybrid.app.repository.SyncOutcome

/**
 * Orchestration des demandes d'analyse : le plugin passe par ici, jamais par les
 * repositories directement.
 */
object AnalyseRequestService {

    /**
     * Enregistre la demande en local, en statut « pending ».
     *
     * Le client est relu d'abord : son `path` est le `parent_path` exigé à l'envoi, et
     * mieux vaut refuser ici, pendant que l'utilisateur est devant le formulaire, que
     * de laisser une demande inenvoyable dans la file.
     */
    fun create(input: AnalyseRequestInput): AnalyseRequest {
        val client = ClientRepository.byUid(input.clientUid)
            ?: error("Client inconnu en local : relancer la mise à jour des données")
        if (client.path.isEmpty()) {
            error("Chemin du client absent : relancer la mise à jour des données")
        }

        return AnalyseRequestRepository.create(input)
    }

    fun list(): List<AnalyseRequest> = AnalyseRequestRepository.all()

    fun byId(id: Long): AnalyseRequest? = AnalyseRequestRepository.byId(id)

    fun sync(id: Long): SyncOutcome = AnalyseRequestRepository.sync(id)

    fun syncAll(): List<Pair<Long, SyncOutcome>> = AnalyseRequestRepository.syncAll()
}
