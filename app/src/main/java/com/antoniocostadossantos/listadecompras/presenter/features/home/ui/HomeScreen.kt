package com.antoniocostadossantos.listadecompras.presenter.features.home.ui

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antoniocostadossantos.listadecompras.core.ui.components.ProductInfoDialog
import com.antoniocostadossantos.listadecompras.core.ui.components.ProductItem
import com.antoniocostadossantos.listadecompras.core.ui.components.ProductOptions
import com.antoniocostadossantos.listadecompras.core.ui.components.SearchBar
import com.antoniocostadossantos.listadecompras.core.ui.components.TotalValue
import com.antoniocostadossantos.listadecompras.core.ui.screens.DefaultEmptyListScreen
import com.antoniocostadossantos.listadecompras.core.ui.screens.DefaultLoadingScreen
import com.antoniocostadossantos.listadecompras.domain.model.Product
import com.antoniocostadossantos.listadecompras.presenter.features.home.viewmodel.HomeIntent
import com.antoniocostadossantos.listadecompras.presenter.features.home.viewmodel.HomeUiViewState
import com.antoniocostadossantos.listadecompras.presenter.features.home.viewmodel.HomeViewModel
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel()
) {
    val uiState by viewModel.homeViewState.collectAsStateWithLifecycle()

    HomeScreenBody(
        modifier = modifier,
        uiState = uiState,
        onSearchValueChange = {
            viewModel.handleIntent(HomeIntent.SearchNewValue(it))
        },
        onIncreaseProductQuantity = { product ->
            viewModel.handleIntent(HomeIntent.IncreaseProductCount(product))
        },
        onDecreaseProductQuantity = { product ->
            viewModel.handleIntent(HomeIntent.DecreaseProductCount(product))
        },
        onPressProduct = { product ->
            viewModel.handleIntent(HomeIntent.ShowProductOptions(product))
        },
        onAddNewProductButtonClick = {
            viewModel.handleIntent(HomeIntent.ShowAddProductBottomSheet)
        },
        onClearSearchBar = {
            viewModel.handleIntent(HomeIntent.ClearSearchBar)
        },
        onDismissProductInfoDialog = {
            viewModel.handleIntent(HomeIntent.HideAddProductBottomSheet)
        },
        onShowWarningMessage = {
            viewModel.handleIntent(HomeIntent.ShowToast(it))
        },
        onSaveButtonClick = { id, productName, productPrice, productCount ->
            viewModel.handleIntent(
                HomeIntent.SaveProduct(
                    id = id,
                    name = productName,
                    price = productPrice,
                    productCount = productCount
                )
            )
        },
        onDismissProductOptionsDialog = {
            viewModel.handleIntent(HomeIntent.HideProductOptions)
        },
        onDeleteItem = { product ->
            viewModel.handleIntent(HomeIntent.DeleteProduct(product))
        },
        onEditItem = { product ->
            viewModel.handleIntent(HomeIntent.EditProduct(product))
        },
        showToastMessage = {
            viewModel.handleIntent(HomeIntent.ShowToast(it))
        },
        clearToast = {
            viewModel.handleIntent(HomeIntent.ClearToast)
        },
        onShowFilterMenu = {
            viewModel.handleIntent(HomeIntent.ShowFilterMenu)
        },
        onHideFilterMenu = {
            viewModel.handleIntent(HomeIntent.HideFilterMenu)
        },
        onFirstOptionClicked = {
            viewModel.handleIntent(HomeIntent.ShowAllProducts)
        },
        onSecondOptionClicked = {
            viewModel.handleIntent(HomeIntent.FilterProductsWithZeroQuantity)
        }
    )
}

@Composable
private fun HomeScreenBody(
    modifier: Modifier = Modifier,
    uiState: HomeUiViewState,
    onSearchValueChange: (String) -> Unit = {},
    onIncreaseProductQuantity: (Product) -> Unit = {},
    onDecreaseProductQuantity: (Product) -> Unit = {},
    onPressProduct: (Product) -> Unit = {},
    onAddNewProductButtonClick: () -> Unit = {},
    onClearSearchBar: () -> Unit = {},
    onDismissProductInfoDialog: () -> Unit = {},
    onDismissProductOptionsDialog: () -> Unit = {},
    onShowWarningMessage: (String) -> Unit = {},
    onSaveButtonClick: (
        productId: Int?,
        productName: String,
        productPrice: Double,
        productCount: Int
    ) -> Unit = { _, _, _, _ -> },
    onDeleteItem: (Product) -> Unit = {},
    onEditItem: (Product) -> Unit = {},
    showToastMessage: (String) -> Unit = {},
    clearToast: () -> Unit = {},
    onShowFilterMenu: () -> Unit = {},
    onHideFilterMenu: () -> Unit = {},
    onFirstOptionClicked: () -> Unit = {},
    onSecondOptionClicked: () -> Unit = {},
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .safeDrawingPadding(),
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                DefaultLoadingScreen()
            } else if (uiState.products.isNotEmpty()) {
                SearchBar(
                    modifier = Modifier
                        .padding(horizontal = 16.dp),
                    searchValue = uiState.searchBarValue,
                    showFilterMenu = uiState.showFilterMenu,
                    onSearchBarValueChange = onSearchValueChange,
                    onClearSearchBar = onClearSearchBar,
                    onShowFilterMenu = onShowFilterMenu,
                    onHideFilterMenu = onHideFilterMenu,
                    onFirstOptionClicked = onFirstOptionClicked,
                    onSecondOptionClicked = onSecondOptionClicked
                )
                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = uiState.products,
                        key = { it.id ?: it.name }
                    ) { product ->
                        ProductItem(
                            product = product,
                            onIncreaseProductQuantity = onIncreaseProductQuantity,
                            onDecreaseProductQuantity = onDecreaseProductQuantity,
                            onPressProduct = onPressProduct
                        )
                    }
                }
                TotalValue(
                    modifier = Modifier
                        .padding(bottom = 8.dp),
                    totalPrice = uiState.totalPrice,
                    onAddNewProductButtonClick = onAddNewProductButtonClick
                )
            } else {
                SearchBar(
                    modifier = Modifier
                        .padding(horizontal = 16.dp),
                    searchValue = uiState.searchBarValue,
                    showFilterMenu = uiState.showFilterMenu,
                    onSearchBarValueChange = onSearchValueChange,
                    onClearSearchBar = onClearSearchBar,
                    onShowFilterMenu = onShowFilterMenu,
                    onHideFilterMenu = onHideFilterMenu,
                    onFirstOptionClicked = onFirstOptionClicked,
                    onSecondOptionClicked = onSecondOptionClicked
                )
                DefaultEmptyListScreen(
                    modifier = Modifier
                        .weight(1f),
                    message = if (uiState.searchBarValue.isNotEmpty()) {
                        "Nenhum produto encontrado para sua busca"
                    } else {
                        "A lista de compras está vazia..."
                    }
                )
                TotalValue(
                    modifier = Modifier
                        .padding(bottom = 8.dp),
                    totalPrice = uiState.totalPrice,
                    onAddNewProductButtonClick = onAddNewProductButtonClick
                )
            }
        }
    }

    if (uiState.isAddProductBottomSheetOpen) {
        ProductInfoDialog(
            onDismissProductInfoDialog = onDismissProductInfoDialog,
            product = uiState.selectedProduct,
            onShowWarningMessage = onShowWarningMessage,
            onSaveButtonClick = onSaveButtonClick
        )
    }

    if (uiState.isProductOptions) {
        uiState.selectedProduct?.let { product ->
            ProductOptions(
                product = product,
                onDismissProductOptionsDialog = onDismissProductOptionsDialog,
                onDeleteItem = onDeleteItem,
                onEditItem = onEditItem,
                showToastMessage = showToastMessage
            )
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val message = uiState.toastMessage
        if (!message.isNullOrEmpty()) {
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            clearToast()
        }
    }
}

@Preview(
    showBackground = true
)
@Composable
private fun HomeScreenPreview() {
    HomeScreenBody(
        uiState = HomeUiViewState(),
    )
}