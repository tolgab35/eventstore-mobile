package com.example.eventstore.domain.repository

import com.example.eventstore.domain.model.Product
import kotlinx.coroutines.flow.Flow

/**
 * Repository Interface for Product operations
 * Data layer'dan domain layer'ı soyutlar
 */
interface ProductRepository {
    
    suspend fun getProductsByClubId(clubId: String): Flow<List<Product>>
    
    suspend fun getProductById(id: String): Product?
    
    suspend fun createProduct(product: Product): Result<Product>
    
    suspend fun updateProduct(product: Product): Result<Product>
    
    suspend fun deleteProduct(id: String): Result<Unit>
}
