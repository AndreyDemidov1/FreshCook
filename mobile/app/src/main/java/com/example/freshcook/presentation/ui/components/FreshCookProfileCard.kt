package com.example.freshcook.presentation.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.freshcook.R

/** State model used to render fresh cook profile. */
enum class FreshCookProfileState(
    @param:StringRes val messageRes: Int,
) {
    GUEST(R.string.voydite_chtoby_sinkhronizirovat_dannye),
    SIGNED_IN(R.string.akkaunt_podklyuchyon),
    SYNCING(R.string.sinkhronizatsiya),
    ERROR(R.string.ne_udalos_sinkhronizirovat),
}

/** Renders the profile card component using the supplied values and callbacks. */
@Composable
fun FreshCookProfileCard(
    userName: String?,
    email: String?,
    state: FreshCookProfileState,
    modifier: Modifier = Modifier,
    avatarUri: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val texts = LocalResources.current
    val content: @Composable () -> Unit = {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (avatarUri.isNullOrBlank()) {
                FreshCookIconTile(
                    iconRes = R.drawable.ic_user_big,
                    size = 62.dp,
                    iconSize = 36.dp,
                    backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                )
            } else {
                FreshCookCatalogImage(
                    imageUrl = avatarUri,
                    contentDescription = texts.getString(R.string.profile_photo),
                    modifier = Modifier.size(62.dp),
                    placeholderRes = R.drawable.ic_user_big,
                    allowFullscreen = true,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = userName?.takeIf(String::isNotBlank) ?: texts.getString(R.string.guest),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                )
                if (!email.isNullOrBlank()) {
                    Text(email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (state != FreshCookProfileState.SIGNED_IN) {
                    Text(
                        text = stringResource(state.messageRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color =
                            if (state ==
                                FreshCookProfileState.ERROR
                            ) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                    )
                }
            }
        }
    }
    if (onClick != null) {
        Card(
            onClick = onClick,
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) { content() }
    } else {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(17.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) { content() }
    }
}
