package com.pratamax.pxclone.core.engine

import android.content.Context
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder
import java.io.File
import java.math.BigInteger
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.Security
import java.security.cert.X509Certificate
import java.util.Date

data class SigningMaterial(
    val privateKey: PrivateKey,
    val certificate: X509Certificate
)

/**
 * Generates and persists a single local RSA-2048 keystore in private app storage.
 * Keeping the same key ensures re-cloning an updated app preserves app data and login state.
 */
class LocalKeystoreManager(private val context: Context) {

    fun getOrCreateSigningMaterial(): SigningMaterial {
        val ksDir = File(context.filesDir, "keystore").apply { mkdirs() }
        val ksFile = File(ksDir, "pxclone_local.p12")

        if (ksFile.exists()) {
            runCatching {
                val ks = KeyStore.getInstance("PKCS12")
                ksFile.inputStream().use { ks.load(it, STORE_PASSWORD) }
                val key = ks.getKey(KEY_ALIAS, STORE_PASSWORD) as PrivateKey
                val cert = ks.getCertificate(KEY_ALIAS) as X509Certificate
                return SigningMaterial(key, cert)
            }.onFailure {
                DiagnosticLogger.log("KEYSTORE", "Keystore lama rusak, membuat ulang...")
                ksFile.delete()
            }
        }

        val bcProvider = BouncyCastleProvider()
        if (Security.getProvider(BouncyCastleProvider.PROVIDER_NAME) == null) {
            Security.addProvider(bcProvider)
        }

        val kpg = KeyPairGenerator.getInstance("RSA")
        kpg.initialize(2048, SecureRandom())
        val keyPair = kpg.generateKeyPair()

        val now = System.currentTimeMillis()
        val notBefore = Date(now - 86_400_000L)
        val notAfter = Date(now + 25L * 365L * 86_400_000L)
        val subject = X500Name("CN=PX-Clone Local Signer, O=PX-Clone, C=ID")
        val serial = BigInteger(64, SecureRandom()).abs()

        val certBuilder = JcaX509v3CertificateBuilder(
            subject,
            serial,
            notBefore,
            notAfter,
            subject,
            keyPair.public
        )
        val signer = JcaContentSignerBuilder("SHA256withRSA")
            .setProvider(bcProvider)
            .build(keyPair.private)

        val cert = JcaX509CertificateConverter()
            .setProvider(bcProvider)
            .getCertificate(certBuilder.build(signer))

        val ks = KeyStore.getInstance("PKCS12")
        ks.load(null, null)
        ks.setKeyEntry(KEY_ALIAS, keyPair.private, STORE_PASSWORD, arrayOf(cert))
        ksFile.outputStream().use { ks.store(it, STORE_PASSWORD) }

        DiagnosticLogger.log("KEYSTORE", "Keystore RSA-2048 lokal berhasil dibuat.")
        return SigningMaterial(keyPair.private, cert)
    }

    companion object {
        private const val KEY_ALIAS = "pxclone"
        private val STORE_PASSWORD = "pxclone-local-signing".toCharArray()
    }
}
