package org.donnico.projectv1.sales.domain.usecase

import org.donnico.projectv1.sales.domain.model.CartItem
import org.donnico.projectv1.sales.domain.model.DiscountType
import org.donnico.projectv1.sales.domain.model.PaymentMethod
import org.donnico.projectv1.sales.domain.model.Sale
import org.donnico.projectv1.sales.domain.model.SaleItem
import org.donnico.projectv1.sales.domain.repository.SalesRepository

class CheckoutSaleUseCase(
    private val salesRepository: SalesRepository,
    private val calculateSaleTotalsUseCase: CalculateSaleTotalsUseCase = CalculateSaleTotalsUseCase()
) {
    suspend operator fun invoke(
        saleId: String,
        sellerUsername: String,
        cartItems: List<CartItem>,
        discountType: DiscountType,
        paymentMethod: PaymentMethod,
        timestamp: Long
    ): Result<Sale> {
        if (cartItems.isEmpty()) {
            return Result.failure(IllegalArgumentException("El carrito está vacío"))
        }
        if (sellerUsername.isBlank()) {
            return Result.failure(IllegalArgumentException("Vendedor no válido"))
        }

        for (item in cartItems) {
            if (item.quantity <= 0) {
                return Result.failure(IllegalArgumentException("Cantidad inválida para ${item.product.name}"))
            }
            if (item.product.stock < item.quantity) {
                return Result.failure(IllegalArgumentException("Stock insuficiente para ${item.product.name} (Disponible: ${item.product.stock}, Requerido: ${item.quantity})"))
            }
        }

        val calculation = calculateSaleTotalsUseCase(cartItems, discountType)

        val saleItems = cartItems.map { cartItem ->
            SaleItem(
                productId = cartItem.product.id,
                productBarcode = cartItem.product.barcode,
                productName = cartItem.product.name,
                unitPrice = cartItem.unitPrice,
                costPrice = cartItem.product.costPrice,
                quantity = cartItem.quantity,
                subtotal = cartItem.subtotal
            )
        }

        val sale = Sale(
            id = saleId,
            timestamp = timestamp,
            sellerUsername = sellerUsername,
            items = saleItems,
            subtotal = calculation.subtotal,
            discountAmount = calculation.discountAmount,
            total = calculation.total,
            paymentMethod = paymentMethod
        )

        val result = salesRepository.registerSale(sale, cartItems)
        return result.fold(
            onSuccess = { Result.success(sale) },
            onFailure = { error -> Result.failure(error) }
        )
    }
}
