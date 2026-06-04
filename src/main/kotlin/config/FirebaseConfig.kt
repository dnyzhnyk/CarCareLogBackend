package com.dnyzhnyk.config

import com.google.auth.oauth2.GoogleCredentials
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import org.slf4j.LoggerFactory

/**
 * Handles the initialization of the Firebase Admin SDK
 */
object FirebaseConfig {

    private val log = LoggerFactory.getLogger(FirebaseConfig::class.java)

    /**
     * Initializes Firebase using the service account credentials from resources
     */
    fun init() {
        if (FirebaseApp.getApps().isNotEmpty()) {
            return
        }

        val serviceAccount = this::class.java.classLoader.getResourceAsStream("firebase-service-account.json")
            ?: throw IllegalArgumentException("Firebase service account file not found in resources")

        val options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .build()

        FirebaseApp.initializeApp(options)
        log.info("Firebase Admin SDK initialized successfully")
    }

}