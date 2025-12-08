package com.example.eventstore.utils

import com.example.eventstore.data.remote.api.SupabaseModule
import io.github.jan.supabase.storage.storage
import java.io.File

/**
 * Image Uploader using Supabase Storage
 * Resim yükleme için yardımcı sınıf
 */
object ImageUploader {
    
    private val storage = SupabaseModule.client.storage

    
    /**
     * Resmi Supabase Storage'a yükler
     * 
     * @param bucketName Storage bucket adı
     * @param file Yüklenecek dosya
     * @param fileName Dosya adı
     * @return Yüklenen resmin public URL'i
     */
    /**
     * Resmi Supabase Storage'a yükler
     * 
     * @param bucketName Storage bucket adı
     * @param file Yüklenecek dosya
     * @param fileName Dosya adı
     * @return Yüklenen resmin public URL'i
     */
    suspend fun uploadImage(
        bucketName: String,
        file: File,
        fileName: String
    ): Result<String> {
        return uploadImage(bucketName, file.readBytes(), fileName)
    }

    /**
     * Resmi Supabase Storage'a yükler (ByteArray)
     *
     * @param bucketName Storage bucket adı
     * @param data Resim verisi (ByteArray)
     * @param fileName Dosya adı
     * @return Yüklenen resmin public URL'i
     */
    suspend fun uploadImage(
        bucketName: String,
        data: ByteArray,
        fileName: String
    ): Result<String> {
        return try {
            val bucket = storage.from(bucketName)
            
            // Dosyayı yükle
            bucket.upload(
                path = fileName,
                data = data
            )
            
            // Public URL'i al
            val publicUrl = bucket.publicUrl(fileName)
            
            Result.success(publicUrl)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    /**
     * Resmi Supabase Storage'dan siler
     * 
     * @param bucketName Storage bucket adı
     * @param fileName Silinecek dosya adı
     */
    suspend fun deleteImage(
        bucketName: String,
        fileName: String
    ): Result<Unit> {
        return try {
            val bucket = storage.from(bucketName)
            bucket.delete(fileName)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
