package com.dnyzhnyk.config

import com.dnyzhnyk.services.ReminderService
import kotlinx.coroutines.*
import org.slf4j.LoggerFactory
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Background scheduler responsible for triggering daily reminder checks
 */
object NotificationScheduler {

    private val log = LoggerFactory.getLogger(NotificationScheduler::class.java)
    private val timeZone = ZoneId.of("Europe/Kyiv")

    /**
     * Starts the scheduler in the provided coroutine scope
     * @param scope The [CoroutineScope] where the background job will run
     */
    fun start(scope: CoroutineScope) {
        log.info("Initializing notification scheduler")

        scope.launch {
            log.info("Notification scheduler background job started")

            try {
                ReminderService.checkAndSendMileageReminders()
                ReminderService.checkAndSendTaskReminders()
            } catch (e: Exception) {
                log.error("Error during initial check: ${e.message}", e)
            }

            while (isActive) {
                try {
                    val delayMillis = calculateDelayUntilNextRun(hour = 10, minute = 0)
                    log.info("Scheduler sleeping. Next push check in ${delayMillis / 1000 / 60} minutes")

                    delay(delayMillis)

                    log.info("Starting daily reminder checks")
                    ReminderService.checkAndSendMileageReminders()
                    ReminderService.checkAndSendTaskReminders()
                    log.info("Daily reminder checks completed successfully")

                } catch (e: Exception) {
                    log.error("Error in notification scheduler: ${e.message}", e)
                    delay(10_000)
                }
            }
        }
    }

    /**
     * Calculates the time duration until the specified hour and minute
     */
    private fun calculateDelayUntilNextRun(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now(timeZone)
        var nextRun = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)

        if (now.isAfter(nextRun) || now.isEqual(nextRun)) {
            nextRun = nextRun.plusDays(1)
        }

        return Duration.between(now, nextRun).toMillis()
    }

}