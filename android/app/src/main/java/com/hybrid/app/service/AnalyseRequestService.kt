package com.hybrid.app.service

import com.hybrid.app.models.AnalyseRequest
import com.hybrid.app.models.AnalyseRequestInput
import com.hybrid.app.repository.AnalyseRequestRepository
import com.hybrid.app.repository.ClientRepository
import com.hybrid.app.repository.SyncOutcome

/**
 * Raison d'un refus du service, portée par `err.code` côté web. C'est un code, jamais
 * une phrase : la traduction est faite côté front (voir app/utils/analyse-request.ts).
 */
enum class AnalyseRequestErrorCode {
    /** Le JSON reçu du web ne correspond pas à `AnalyseRequestInput`. */
    INVALID_INPUT,
    /** Le client choisi n'est plus en base locale : relancer la mise à jour. */
    CLIENT_NOT_FOUND,
    /** Le client est en base mais sans chemin Plone : relancer la mise à jour. */
    CLIENT_PATH_MISSING,
    /** L'écriture en base a échoué : rien n'a été enregistré. */
    SAVE_FAILED,
    /** La lecture des demandes enregistrées a échoué. */
    LIST_FAILED,
}

/** Refus attendu du service : le plugin en fait un `call.reject(..., code)`. */
class AnalyseRequestError(val errorCode: AnalyseRequestErrorCode) : Exception(errorCode.name)

/**
 * Orchestration des demandes d'analyse : le plugin passe par ici, jamais par les
 * repositories directement.
 */
object AnalyseRequestService {

    fun create(input: AnalyseRequestInput): AnalyseRequest {
        val client = ClientRepository.byUid(input.clientUid)
            ?: throw AnalyseRequestError(AnalyseRequestErrorCode.CLIENT_NOT_FOUND)
        if (client.path.isEmpty()) {
            throw AnalyseRequestError(AnalyseRequestErrorCode.CLIENT_PATH_MISSING)
        }

        return AnalyseRequestRepository.create(input)
    }

    fun list(): List<AnalyseRequest> = AnalyseRequestRepository.all()

    fun byId(id: Long): AnalyseRequest? = AnalyseRequestRepository.byId(id)

    fun sync(id: Long): SyncOutcome = AnalyseRequestRepository.sync(id)

    fun syncAll(): List<Pair<Long, SyncOutcome>> = AnalyseRequestRepository.syncAll()
}
