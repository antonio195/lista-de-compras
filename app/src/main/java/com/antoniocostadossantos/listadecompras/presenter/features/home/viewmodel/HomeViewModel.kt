package com.antoniocostadossantos.listadecompras.presenter.features.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antoniocostadossantos.listadecompras.core.extensions.formatPrice
import com.antoniocostadossantos.listadecompras.core.extensions.normalize
import com.antoniocostadossantos.listadecompras.domain.model.Product
import com.antoniocostadossantos.listadecompras.domain.repositories.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _homeViewState = MutableStateFlow(HomeUiViewState(isLoading = true))
    val homeViewState: StateFlow<HomeUiViewState> = _homeViewState.asStateFlow()

    private var allProducts: List<Product> = emptyList()
    private var searchQuery: String = ""
    private var showZeroQuantityOnly: Boolean = false

    init {
        // Coleta única do banco: mantém a lista completa como fonte da verdade.
        viewModelScope.launch {
            productRepository.getAllProducts().collect { products ->
                allProducts = products.sortedBy { it.name }
                _homeViewState.update {
                    it.copy(
                        isLoading = false,
                        products = filteredProducts(),
                        totalPrice = allProducts
                            .sumOf { product -> product.unitPrice * product.itemCount }
                            .formatPrice()
                    )
                }
            }
        }
    }

    fun handleIntent(intent: HomeIntent) {
        when (intent) {
            HomeIntent.HideAddProductBottomSheet -> hideAddProductBottomSheet()
            HomeIntent.ShowAddProductBottomSheet -> showAddProductBottomSheet()
            HomeIntent.HideProductOptions -> hideProductOptions()
            HomeIntent.ClearToast -> clearToastMessage()
            HomeIntent.ClearSearchBar -> clearSearchBar()
            is HomeIntent.SearchNewValue -> onChangeSearchBarValue(intent.newSearchValue)
            is HomeIntent.ShowToast -> showMessage(intent.message)
            is HomeIntent.DeleteProduct -> deleteProduct(intent.product)
            is HomeIntent.EditProduct -> editProduct(intent.product)
            is HomeIntent.ShowProductOptions -> showProductOptions(intent.product)
            is HomeIntent.SaveProduct -> saveNewProduct(
                id = intent.id,
                name = intent.name,
                price = intent.price,
                productCount = intent.productCount
            )

            is HomeIntent.IncreaseProductCount -> changeProductCount(intent.product, 1)
            is HomeIntent.DecreaseProductCount -> changeProductCount(intent.product, -1)

            HomeIntent.HideFilterMenu -> changeFilterMenuState(false)
            HomeIntent.ShowFilterMenu -> changeFilterMenuState(true)
            HomeIntent.FilterProductsWithZeroQuantity -> {
                showZeroQuantityOnly = true
                updateFilteredProducts()
                changeFilterMenuState(false)
            }

            HomeIntent.ShowAllProducts -> {
                showZeroQuantityOnly = false
                updateFilteredProducts()
                changeFilterMenuState(false)
            }
        }
    }

    private fun filteredProducts(): List<Product> {
        var result = allProducts
        if (showZeroQuantityOnly) {
            result = result.filter { it.itemCount == 0 }
        }
        if (searchQuery.isNotBlank()) {
            val query = searchQuery.lowercase().normalize()
            result = result.filter {
                it.name.lowercase().normalize().contains(query)
            }
        }
        return result
    }

    private fun updateFilteredProducts() {
        _homeViewState.update {
            it.copy(products = filteredProducts())
        }
    }

    private fun onChangeSearchBarValue(newSearchValue: String) {
        searchQuery = newSearchValue
        _homeViewState.update {
            it.copy(
                searchBarValue = newSearchValue,
                products = filteredProducts()
            )
        }
    }

    private fun clearSearchBar() {
        searchQuery = ""
        _homeViewState.update {
            it.copy(
                searchBarValue = "",
                products = filteredProducts()
            )
        }
    }

    private fun changeFilterMenuState(newValue: Boolean) {
        _homeViewState.update {
            it.copy(showFilterMenu = newValue)
        }
    }

    private fun showMessage(message: String) {
        _homeViewState.update {
            it.copy(toastMessage = message)
        }
    }

    private fun clearToastMessage() {
        _homeViewState.update {
            it.copy(toastMessage = null)
        }
    }

    private fun editProduct(product: Product) {
        _homeViewState.update {
            it.copy(
                selectedProduct = product,
                isProductOptions = false,
                isAddProductBottomSheetOpen = true
            )
        }
    }

    private fun deleteProduct(product: Product) {
        _homeViewState.update {
            it.copy(
                selectedProduct = null,
                isProductOptions = false
            )
        }
        viewModelScope.launch {
            productRepository.deleteProduct(product)
        }
    }

    private fun changeProductCount(product: Product, delta: Int) {
        val newItemCount = (product.itemCount + delta).coerceAtLeast(0)
        val updated = product.copy(
            itemCount = newItemCount,
            totalPrice = (product.unitPrice * newItemCount).formatPrice()
        )
        viewModelScope.launch {
            productRepository.updateProduct(updated)
        }
    }

    private fun saveNewProduct(
        id: Int?,
        name: String,
        price: Double,
        productCount: Int,
    ) {
        viewModelScope.launch {
            val totalPrice = price * productCount
            val newProduct = Product(
                id = id,
                name = name,
                unitPrice = price,
                totalPrice = totalPrice.formatPrice(),
                itemCount = productCount
            )
            productRepository.newProduct(newProduct)
            hideAddProductBottomSheet()
        }
    }

    private fun showProductOptions(product: Product) {
        _homeViewState.update {
            it.copy(
                isProductOptions = true,
                selectedProduct = product
            )
        }
    }

    private fun hideProductOptions() {
        _homeViewState.update {
            it.copy(isProductOptions = false)
        }
    }

    private fun showAddProductBottomSheet() {
        _homeViewState.update {
            it.copy(isAddProductBottomSheetOpen = true)
        }
    }

    private fun hideAddProductBottomSheet() {
        _homeViewState.update {
            it.copy(
                isAddProductBottomSheetOpen = false,
                selectedProduct = null
            )
        }
    }
}
