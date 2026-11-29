package com.antoniocostadossantos.listadecompras.core.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.antoniocostadossantos.listadecompras.core.extensions.toCurrencyString
import com.antoniocostadossantos.listadecompras.domain.model.Product

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductInfoDialog(
    modifier: Modifier = Modifier,
    product: Product?,
    onShowWarningMessage: (String) -> Unit,
    onDismissProductInfoDialog: () -> Unit,
    onSaveButtonClick: (
        productId: Int?,
        productName: String,
        productPrice: Double,
        productCount: Int
    ) -> Unit,
) {
    val isEditing = product != null

    BasicAlertDialog(
        onDismissRequest = onDismissProductInfoDialog
    ) {
        Card {
            Column(
                modifier = modifier
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val defaultPrice = product?.unitPrice?.toCurrencyString().orEmpty()
                val defaultCount = product?.itemCount?.toString().orEmpty()
                var productName by remember(product?.id) { mutableStateOf(product?.name.orEmpty()) }
                var productPrice by remember(product?.id) { mutableStateOf(defaultPrice) }
                var productCount by remember(product?.id) { mutableStateOf(defaultCount) }

                Text(
                    modifier = Modifier
                        .fillMaxWidth(),
                    text = if (isEditing) "Editar produto" else "Adicionar novo produto",
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontSize = 22.sp,
                    )
                )

                Spacer(
                    modifier = Modifier
                        .size(size = 16.dp)
                )

                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = productName,
                    onValueChange = { productName = it },
                    label = { Text("Nome do produto") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    )
                )

                Spacer(
                    modifier = Modifier
                        .size(size = 16.dp)
                )

                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = productPrice,
                    onValueChange = {
                        productPrice = it.replace(",", ".")
                    },
                    label = { Text("Preço do produto") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    )
                )

                Spacer(
                    modifier = Modifier
                        .size(size = 16.dp)
                )

                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth(),
                    value = productCount,
                    onValueChange = {
                        productCount = it.replace(",", ".")
                    },
                    label = { Text("Quantidade do produto") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    )
                )

                Spacer(
                    modifier = Modifier
                        .size(size = 16.dp)
                )

                OutlinedButton(
                    onClick = {
                        val newProductPrice = productPrice.toDoubleOrNull() ?: 0.0
                        val newProductCount = productCount.toIntOrNull() ?: 0

                        when {
                            productName.isBlank() ->
                                onShowWarningMessage("Insira o nome do produto")

                            productPrice.isNotEmpty() && productPrice.toDoubleOrNull() == null ->
                                onShowWarningMessage("Preço inválido")

                            productCount.isNotEmpty() && productCount.toIntOrNull() == null ->
                                onShowWarningMessage("Quantidade inválida")

                            else -> onSaveButtonClick(
                                product?.id,
                                productName.trim(),
                                newProductPrice,
                                newProductCount
                            )
                        }
                    }
                ) {
                    Text(
                        modifier = Modifier
                            .fillMaxWidth(),
                        text = "Salvar",
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = 16.sp,
                        )
                    )
                }
            }
        }
    }
}