package com.www.wythuk.data.network

import java.io.ByteArrayOutputStream
import java.security.SecureRandom

/**
 * WARP repair I1 signature catalogue.
 *
 * I1 is emitted in AmneziaWG CPS syntax. Keep each profile independent so a failed
 * handshake can move to a different packet family on the next repair attempt.
 */
enum class WarpI1Profile(val label: String) {
    QUIC_INITIAL("QUIC Initial"),
    DNS_QUERY("DNS Query"),
    RANDOM_NOISE("Random Noise"),
    TLS_CLIENT_HELLO("TLS ClientHello"),
    HTTP3("HTTP/3"),
    DTLS("DTLS"),
    SIP("SIP"),
}

object WarpI1Signature {
    private val random = SecureRandom()
    private val exampleHost = "example.com"

    fun generate(profile: WarpI1Profile): String {
        val payload = when (profile) {
            WarpI1Profile.QUIC_INITIAL -> quicPacket(zeroRtt = false)
            WarpI1Profile.DNS_QUERY -> dnsQuery()
            WarpI1Profile.RANDOM_NOISE -> randomBytes(96 + random.nextInt(65))
            WarpI1Profile.TLS_CLIENT_HELLO -> tlsClientHello()
            WarpI1Profile.HTTP3 -> quicPacket(zeroRtt = true)
            WarpI1Profile.DTLS -> dtlsClientHello()
            WarpI1Profile.SIP -> sipRegister()
        }
        val padding = 8 + random.nextInt(25)
        return "<r $padding><b 0x${payload.toHex()}>"
    }

    private fun quicPacket(zeroRtt: Boolean): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(if (zeroRtt) 0xD0 else 0xC0)
        out.write(byteArrayOf(0, 0, 0, 1)) // QUIC v1
        val dcid = randomBytes(8 + random.nextInt(13))
        val scid = randomBytes(random.nextInt(13))
        out.write(dcid.size)
        out.write(dcid)
        out.write(scid.size)
        out.write(scid)
        if (!zeroRtt) out.write(0) // Initial token length
        val packetNumber = randomBytes(4)
        val protectedPayload = randomBytes(if (zeroRtt) 32 else 24)
        out.write(packetNumber.size + protectedPayload.size)
        out.write(packetNumber)
        out.write(protectedPayload)
        return out.toByteArray()
    }

    private fun dnsQuery(): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(randomBytes(2))
        out.write(byteArrayOf(0x01, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00))
        exampleHost.split('.').forEach { label ->
            val bytes = label.toByteArray(Charsets.US_ASCII)
            out.write(bytes.size)
            out.write(bytes)
        }
        out.write(0)
        out.write(byteArrayOf(0x00, 0x01, 0x00, 0x01)) // A / IN
        return out.toByteArray()
    }

    private fun tlsClientHello(): ByteArray {
        val host = exampleHost.toByteArray(Charsets.US_ASCII)
        val serverName = byteArrayOf(0x00) + u16(host.size) + host
        val serverNameList = u16(serverName.size) + serverName
        val sniExtension = u16(0) + u16(serverNameList.size) + serverNameList

        val body = byteArrayOf(0x03, 0x03) +
            randomBytes(32) +
            byteArrayOf(0x00) + // session ID
            byteArrayOf(0x00, 0x02, 0x13, 0x01) + // TLS_AES_128_GCM_SHA256
            byteArrayOf(0x01, 0x00) + // null compression
            u16(sniExtension.size) + sniExtension
        val handshake = byteArrayOf(0x01) + u24(body.size) + body
        return byteArrayOf(0x16, 0x03, 0x01) + u16(handshake.size) + handshake
    }

    private fun dtlsClientHello(): ByteArray {
        val body = byteArrayOf(0xFE.toByte(), 0xFD.toByte()) +
            randomBytes(32) +
            byteArrayOf(0x00, 0x00) + // session ID and cookie
            byteArrayOf(0x00, 0x02, 0xC0.toByte(), 0x2F) + // cipher suite
            byteArrayOf(0x01, 0x00) + // null compression
            byteArrayOf(0x00, 0x00) // no extensions
        val handshake = byteArrayOf(0x01) + u24(body.size) +
            byteArrayOf(0x00, 0x00) + // message sequence
            byteArrayOf(0x00, 0x00, 0x00) + u24(body.size) + body
        val record = byteArrayOf(0x16, 0xFE.toByte(), 0xFD.toByte()) +
            byteArrayOf(0x00, 0x00) + randomBytes(6) + u16(handshake.size) + handshake
        return record
    }

    private fun sipRegister(): ByteArray {
        val branch = randomBytes(5).toHex()
        val tag = randomBytes(4).toHex()
        val callId = randomBytes(8).toHex()
        val message = listOf(
            "REGISTER sip:$exampleHost SIP/2.0",
            "Via: SIP/2.0/UDP client.example.com;branch=z9hG4bK$branch",
            "Max-Forwards: 70",
            "To: <sip:user@$exampleHost>",
            "From: <sip:user@$exampleHost>;tag=$tag",
            "Call-ID: $callId@$exampleHost",
            "CSeq: 1 REGISTER",
            "Contact: <sip:user@client.example.com>",
            "Content-Length: 0",
            "",
            "",
        ).joinToString("\r\n")
        return message.toByteArray(Charsets.US_ASCII)
    }

    private fun randomBytes(size: Int): ByteArray = ByteArray(size).also { random.nextBytes(it) }

    private fun u16(value: Int): ByteArray =
        byteArrayOf((value ushr 8).toByte(), value.toByte())

    private fun u24(value: Int): ByteArray =
        byteArrayOf((value ushr 16).toByte(), (value ushr 8).toByte(), value.toByte())

    private fun ByteArray.toHex(): String =
        joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }
}
