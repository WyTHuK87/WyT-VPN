package com.www.wythuk.data.network

import java.net.Inet4Address
import java.net.InetAddress

/** The parts of a WARP config that can be changed without registering a new device */
data class WarpParams(
    val dns: String,
    val endpoint: String,
    val jc: Int,
    val jmin: Int,
    val jmax: Int,
    val i1: String,
) {
    /** Returns [quickConfig] with these values, keys and addresses stay as they are */
    fun applyTo(quickConfig: String): String {
        val values =
            mapOf(
                "DNS" to dns,
                "Jc" to jc.toString(),
                "Jmin" to jmin.toString(),
                "Jmax" to jmax.toString(),
                "I1" to i1,
                "Endpoint" to endpoint,
            )
        val result = mutableListOf<String>()
        quickConfig.lines().forEach { line ->
            val key = line.substringBefore('=').trim()
            if (values.keys.none { it.equals(key, ignoreCase = true) }) result.add(line)
            if (line.trim().equals("[Interface]", ignoreCase = true)) {
                values
                    .filter { it.key != "Endpoint" && it.value.isNotBlank() }
                    .forEach { result.add("${it.key} = ${it.value}") }
            }
            if (line.trim().equals("[Peer]", ignoreCase = true)) {
                result.add("Endpoint = $endpoint")
            }
        }
        return result.joinToString("\n")
    }

    companion object {
        private const val WARP_PEER_KEY = "bmXOC+F1FxEMF9dyiK2H5/1SUtzH0JuVo51h2wPfgyo="

        private val HOSTS = listOf("162.159.192.", "162.159.195.", "188.114.96.", "188.114.97.")
        private val PORTS = listOf(500, 854, 880, 908, 945, 1701, 2408, 2506, 4177, 4500, 8854)
        fun isWarp(name: String, quickConfig: String): Boolean =
            name.startsWith("WARP", ignoreCase = true) || WARP_PEER_KEY in quickConfig

        /** Random combinations used to find one that gets a handshake */
        fun variants(count: Int, dns: String): List<WarpParams> {
            val i1Profiles = WarpI1Profile.entries.shuffled()
            return (0 until count).map { attempt ->
                val jmin = (40..70).random()
                WarpParams(
                    dns = dns,
                    endpoint = HOSTS.random() + (1..10).random() + ":" + PORTS.random(),
                    jc = (7..20).random(),
                    jmin = jmin,
                    jmax = jmin + listOf(30, 100, 500, 900).random(),
                    // Cycle through distinct protocol families before repeating any profile.
                    i1 = WarpI1Signature.generate(i1Profiles[attempt % i1Profiles.size]),
                )
            }
        }
    }
}

/** [address] is a host name, or a fixed list of IPs for the public resolvers */
data class DnsOption(val name: String, val address: String, val isHost: Boolean = true) {
    /** Current IPv4 addresses, null if the name does not resolve. Blocking, needs the network */
    fun resolve(): String? {
        if (!isHost) return address
        return runCatching {
                InetAddress.getAllByName(address)
                    .filterIsInstance<Inet4Address>()
                    .mapNotNull { it.hostAddress }
                    .take(2)
                    .joinToString(", ")
            }
            .getOrNull()
            ?.ifBlank { null }
    }

    companion object {
        /** In the order they are tried. Public resolvers substitute nothing, so they are last */
        val ALL =
            listOf(
                DnsOption("WebShift", "d.webshiftvpn.ru"),
                DnsOption("Перевал", "free.pereval.top"),
                DnsOption("GeoDema", "dns.geodema.love"),
                DnsOption("GeoHide", "geohide.ru"),
                DnsOption("MagicDNS", "dns.magicdns.ru"),
                DnsOption("Malw.link", "dns.malw.link"),
                DnsOption("Cloudflare", "1.1.1.1, 1.0.0.1", isHost = false),
                DnsOption("Google", "8.8.8.8, 8.8.4.4", isHost = false),
            )
    }
}
