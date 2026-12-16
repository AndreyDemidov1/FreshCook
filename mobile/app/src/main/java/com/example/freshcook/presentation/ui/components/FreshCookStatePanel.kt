package com.example.freshcook.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.freshcook.R
import com.example.freshcook.presentation.common.LocalCompactHeight

/** State model used to render fresh cook screen. */
enum class FreshCookScreenState(
    @param:StringRes val titleRes: Int,
    @param:StringRes val descriptionRes: Int,
    @param:DrawableRes val iconRes: Int,
) {
    EMPTY(R.string.dobav_pervyy_produkt, R.string.nachni_s_ruchnogo_vvoda, R.drawable.ic_plus_large),
    LOADING(R.string.podbiraem_retsepty, R.string.proveryaem_dostupnye_ingredienty, R.drawable.ic_recipe_large),
    OFFLINE(R.string.net_soedineniya, R.string.lokalnye_dannye_sokhraneny, R.drawable.ic_wifi),
    ERROR(R.string.oshibka_servera, R.string.prover_soedinenie_i_povtori, R.drawable.ic_exclamation),
    NO_CAMERA(R.string.kamera_nedostupna, R.string.razreshi_dostup_ili_vvedi, R.drawable.ic_camera),
}

/** Содержимое карточек пустых состояний, ошибок и загрузки из макетов. */
@Composable
fun FreshCookStatePanel(
    state: FreshCookScreenState,
    modifier: Modifier = Modifier,
    title: String = stringResource(state.titleRes),
    description: String = stringResource(state.descriptionRes),
) {
    val compactHeight = LocalCompactHeight.current
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
    ) {
        if (compactHeight) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                StatePanelIcon(state, compact = true)
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                    Text(
                        description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth().heightIn(min = 328.dp).padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatePanelIcon(state, compact = false)
                Text(
                    text = title,
                    modifier = Modifier.padding(top = 22.dp),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = description,
                    modifier = Modifier.padding(top = 12.dp).heightIn(min = 40.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun StatePanelIcon(
    state: FreshCookScreenState,
    compact: Boolean,
) {
    Surface(
        modifier = Modifier.size(if (compact) 56.dp else 132.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(state.iconRes),
                contentDescription = null,
                modifier = Modifier.size(if (compact) 28.dp else 58.dp),
                tint = freshCookIconTintForTheme(state.iconRes),
            )
            if (state == FreshCookScreenState.LOADING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(if (compact) 44.dp else 92.dp),
                    color = MaterialTheme.colorScheme.primary,
                    strokeWidth = 3.dp,
                )
            }
        }
    }
}
