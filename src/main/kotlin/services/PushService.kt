package com.dnyzhnyk.services

import com.google.firebase.messaging.AndroidConfig
import com.google.firebase.messaging.AndroidNotification
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingException
import com.google.firebase.messaging.Message
import com.google.firebase.messaging.MessagingErrorCode
import org.slf4j.LoggerFactory

/**
 * Service responsible for interacting with Firebase Cloud Messaging
 */
object PushService {

    private val log = LoggerFactory.getLogger(PushService::class.java)

    /**
     * Sends a localized push notification to a specific device
     */
    fun sendPushNotification(
        fcmToken: String,
        titleLocKey: String,
        bodyLocKey: String,
        bodyLocArgs: List<String> = emptyList()
    ): Boolean {
        return try {
            val message = Message.builder()
                .setToken(fcmToken)
                .setAndroidConfig(
                    AndroidConfig.builder()
                        .setNotification(
                            AndroidNotification.builder()
                                .setTitleLocalizationKey(titleLocKey)
                                .setBodyLocalizationKey(bodyLocKey)
                                .addAllBodyLocalizationArgs(bodyLocArgs)
                                .build()
                        )
                        .build()
                )
                .build()

            val response = FirebaseMessaging.getInstance().send(message)
            log.debug("Successfully sent localized push notification! Message ID: {}", response)
            true

        } catch (e: FirebaseMessagingException) {
            if (e.messagingErrorCode == MessagingErrorCode.UNREGISTERED) {
                log.info("Device token is no longer valid")
                false
            } else {
                log.error("Firebase API error: ${e.message}", e)
                true
            }
        } catch (e: Exception) {
            log.error("Unknown error while sending push notification: ${e.message}", e)
            true
        }
    }

}