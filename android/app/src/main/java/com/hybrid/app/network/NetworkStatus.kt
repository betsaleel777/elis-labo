package com.hybrid.app.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

private var connectivity: ConnectivityManager? = null

fun initNetworkStatus(context: Context) {
    if (connectivity == null) {
        connectivity = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    }
}

/**
 * Un transport capable d'atteindre Internet est-il actif ? Répond false si
 * initNetworkStatus n'a pas été appelé : mieux vaut ne rien envoyer que planter.
 */
fun isOnline(): Boolean {
    val manager = connectivity ?: return false
    val capabilities = manager.getNetworkCapabilities(manager.activeNetwork) ?: return false
    return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
}
