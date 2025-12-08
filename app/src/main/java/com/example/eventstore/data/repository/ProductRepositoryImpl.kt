package com.example.eventstore.data.repository

import com.example.eventstore.data.remote.api.SupabaseModule
import com.example.eventstore.data.remote.dto.ProductDto
import com.example.eventstore.domain.model.Product
import com.example.eventstore.domain.repository.ProductRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Product Repository Implementation
 * Supabase products tablosundan veri çeker
 */
class ProductRepositoryImpl : ProductRepository {
    
    private val supabase = SupabaseModule.client
    
    override suspend fun getProductsByClubId(clubId: String): Flow<List<Product>> = flow {
        try {
            val products = supabase.from(SupabaseModule.Tables.PRODUCTS)
                .select {
                    filter {
                        eq("club_id", clubId)
                        eq("is_active", true)
                    }
                }
                .decodeList<ProductDto>()
            
            emit(products.map { it.toDomain() })
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
    
    override suspend fun getProductById(id: String): Product? {
        return try {
            val product = supabase.from(SupabaseModule.Tables.PRODUCTS)
                .select {
                    filter {
                        eq("id", id)
                    }
                }
                .decodeSingle<ProductDto>()
            
            product.toDomain()
        } catch (e: Exception) {
            null
        }
    }
    
    override suspend fun createProduct(product: Product): Result<Product> {
        return try {
            val dto = product.toDto()
            val created = supabase.from(SupabaseModule.Tables.PRODUCTS)
                .insert(dto) {
                    select()
                }
                .decodeSingle<ProductDto>()
            
            Result.success(created.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updateProduct(product: Product): Result<Product> {
        return try {
            val dto = product.toDto()
            val updated = supabase.from(SupabaseModule.Tables.PRODUCTS)
                .update(dto) {
                    filter {
                        eq("id", product.id)
                    }
                    select()
                }
                .decodeSingle<ProductDto>()
            
            Result.success(updated.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteProduct(id: String): Result<Unit> {
        return try {
            supabase.from(SupabaseModule.Tables.PRODUCTS)
                .delete {
                    filter {
                        eq("id", id)
                    }
                }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Mapper functions
    private fun ProductDto.toDomain() = Product(
        id = id ?: "",
        clubId = clubId,
        name = name,
        price = price,
        imageUrl = imageUrl,
        isActive = isActive,
        createdAt = createdAt
    )
    
    private fun Product.toDto() = ProductDto(
        id = if (id.isEmpty()) null else id,
        clubId = clubId,
        name = name,
        price = price,
        imageUrl = imageUrl,
        isActive = isActive,
        createdAt = createdAt
    )
}
