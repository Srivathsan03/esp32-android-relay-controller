package com.sri.relay.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

object NetworkUtils {

    class NetworkBinding(
        private val connectivityManager: ConnectivityManager,
        private val callback: ConnectivityManager.NetworkCallback?
    ) {
        fun release() {
            try {
                connectivityManager.bindProcessToNetwork(null)
                if (callback != null) {
                    connectivityManager.unregisterNetworkCallback(callback)
                }
            } catch (_: Exception) {}
        }
    }

    /**
     * Connects and binds process traffic to the ESP32 Setup AP ("Sri-ESP32-Setup").
     * 1. Checks if already connected to a Wi-Fi network on 192.168.4.x subnet.
     * 2. If not, uses WifiNetworkSpecifier on Android 10+ to connect to the AP.
     */
    suspend fun connectAndBindToEsp32Ap(
        context: Context,
        ssid: String = "Sri-ESP32-Setup",
        passphrase: String = "TemporaryPwd"
    ): NetworkBinding? {
        val connectivityManager =
            context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        // First check if phone is ALREADY connected to a Wi-Fi network on 192.168.4.x subnet
        @Suppress("DEPRECATION")
        val esp32Network = connectivityManager.allNetworks.firstOrNull { network ->
            val caps = connectivityManager.getNetworkCapabilities(network)
            val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            val linkProps = connectivityManager.getLinkProperties(network)
            val isEsp32Subnet = linkProps?.linkAddresses?.any {
                it.address.hostAddress?.startsWith("192.168.4.") == true
            } == true
            isWifi && isEsp32Subnet
        }

        if (esp32Network != null) {
            connectivityManager.bindProcessToNetwork(esp32Network)
            return NetworkBinding(connectivityManager, null)
        }

        // If not already connected to 192.168.4.x, request connection via WifiNetworkSpecifier on Android 10+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val specifier = WifiNetworkSpecifier.Builder()
                .setSsid(ssid)
                .setWpa2Passphrase(passphrase)
                .build()

            val request = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .removeCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .setNetworkSpecifier(specifier)
                .build()

            return suspendCancellableCoroutine { continuation ->
                var isResumed = false
                val callback = object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        connectivityManager.bindProcessToNetwork(network)
                        if (!isResumed) {
                            isResumed = true
                            continuation.resume(NetworkBinding(connectivityManager, this))
                        }
                    }

                    override fun onUnavailable() {
                        if (!isResumed) {
                            isResumed = true
                            continuation.resume(null)
                        }
                    }
                }

                try {
                    connectivityManager.requestNetwork(request, callback)
                } catch (e: Exception) {
                    e.printStackTrace()
                    if (!isResumed) {
                        isResumed = true
                        continuation.resume(null)
                    }
                }

                continuation.invokeOnCancellation {
                    try {
                        connectivityManager.bindProcessToNetwork(null)
                        connectivityManager.unregisterNetworkCallback(callback)
                    } catch (_: Exception) {}
                }
            }
        } else {
            @Suppress("DEPRECATION")
            val anyWifiNetwork = connectivityManager.allNetworks.firstOrNull { network ->
                val caps = connectivityManager.getNetworkCapabilities(network)
                caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
            }

            return if (anyWifiNetwork != null) {
                connectivityManager.bindProcessToNetwork(anyWifiNetwork)
                NetworkBinding(connectivityManager, null)
            } else {
                null
            }
        }
    }
}
