package com.dnyzhnyk.services

import software.amazon.awssdk.auth.credentials.EnvironmentVariableCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest
import java.time.Duration
import java.util.UUID

/**
 * Service responsible for handling AWS S3 operations via presigned URLs
 */
object S3Service {

    private val bucketName = System.getenv("S3_BUCKET_NAME") ?: "carcarelog-images-bucket"

    private val presigner = S3Presigner.builder()
        .region(Region.EU_CENTRAL_1)
        .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
        .build()

    private val s3Client = S3Client.builder()
        .region(Region.EU_CENTRAL_1)
        .credentialsProvider(EnvironmentVariableCredentialsProvider.create())
        .build()

    /**
     * Generates a temporary presigned URL for viewing or downloading an image from S3
     * @param objectKey The exact path/key of the file stored in S3
     * @return A temporary, publicly accessible URL string
     */
    fun generateViewUrl(objectKey: String): String {
        val getObjectRequest = GetObjectRequest.builder()
            .bucket(bucketName)
            .key(objectKey)
            .build()

        val presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofHours(1))
            .getObjectRequest(getObjectRequest)
            .build()

        return presigner.presignGetObject(presignRequest).url().toString()
    }

    /**
     * Generates a temporary presigned URL for uploading an avatar or vehicle image to S3
     * @param userId The ID of the user uploading the image
     * @return A [Pair] containing the presigned upload URL and the generated S3 object key
     */
    fun generateUploadUrl(userId: Int): Pair<String, String> {
        val fileName = "${UUID.randomUUID()}.jpg"
        val objectKey = "users/$userId/$fileName"
        return generateCustomUploadUrl(objectKey)
    }

    /**
     * Generates a temporary presigned URL for uploading an object to a specific key
     * @param objectKey The exact target path/key in S3
     * @return A [Pair] containing the presigned upload URL and the S3 object key
     */
    fun generateCustomUploadUrl(objectKey: String): Pair<String, String> {
        val putObjectRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(objectKey)
            .contentType("image/jpeg")
            .build()

        val presignRequest = PutObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(15))
            .putObjectRequest(putObjectRequest)
            .build()

        val uploadUrl = presigner.presignPutObject(presignRequest).url().toString()
        return Pair(uploadUrl, objectKey)
    }

    /**
     * Physically deletes an object from the S3 bucket
     * @param objectKey The exact path/key of the file to delete
     */
    fun deleteFile(objectKey: String) {
        try {
            val deleteRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build()
            s3Client.deleteObject(deleteRequest)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

}