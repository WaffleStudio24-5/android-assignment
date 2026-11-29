package com.mca.androidseminar2026.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mca.androidseminar2026.data.MenuData
import com.mca.androidseminar2026.uistate.RecommendationUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** TODO: 목록·로딩·캐시·빈 상태·오류와 재시도를 표시하세요. */
@Composable
fun RecommendationScreen(
    state: RecommendationUiState,
    onRefresh: () -> Unit,
    onAddToCart: (Map<Int, Int>) -> Unit,
    onBack: () -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("뒤로") }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("추천 조합", style = MaterialTheme.typography.headlineLarge)
                TextButton(onClick = onRefresh, enabled = !state.isLoading) {
                    Text(if (state.isLoading) "갱신 중..." else "새로고침")
                }
            }
            if (state.updatedAtEpochMillis != null) {
                val dateStr = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.KOREA).format(Date(state.updatedAtEpochMillis))
                Text("마지막 성공 갱신: $dateStr", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        if (state.isLoading) {
            item {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }
        }

        state.errorMessage?.let { message ->
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(message, color = MaterialTheme.colorScheme.onErrorContainer)
                        Button(onClick = onRefresh) { Text("다시 시도") }
                    }
                }
            }
        }

        if (state.recommendations.isEmpty() && state.hasSucceedAtLeastOnce && !state.isLoading) {
            item {
                Text("추천 조합이 없어요.", style = MaterialTheme.typography.bodyLarge)
            }
        }

        items(state.recommendations, key = { it.id }) { combo ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(combo.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(combo.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    val totalQuantity = combo.quantities.values.sum()
                    val totalPrice = combo.quantities.entries.sumOf { (menuId, qty) ->
                        val menu = MenuData.items.find { it.id == menuId }
                        (menu?.price ?: 0).toLong() * qty
                    }

                    combo.quantities.forEach { (menuId, qty) ->
                        val menu = MenuData.items.find { it.id == menuId }
                        if (menu != null) {
                            val itemPrice = NumberFormat.getNumberInstance(Locale.KOREA).format(menu.price.toLong() * qty)
                            Text("• ${menu.name} × $qty (${itemPrice}원)", style = MaterialTheme.typography.bodyMedium)
                        }
                    }

                    val formattedTotal = NumberFormat.getNumberInstance(Locale.KOREA).format(totalPrice)
                    Text("전체 ${totalQuantity}개 · ${formattedTotal}원", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                    Button(onClick = { onAddToCart(combo.quantities) }) {
                        Text("장바구니에 담기")
                    }
                }
            }
        }
    }
}
