package com.maximaozh.gymapp.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.maximaozh.gymapp.data.remote.dto.MembershipState

@Composable
fun MembershipStateBadge(
    stateCode: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val label: String
    val container: Color
    val content: Color

    when (MembershipState.fromCode(stateCode)) {
        MembershipState.ACTIVE -> {
            label = "Активен"
            container = colors.primaryContainer
            content = colors.onPrimaryContainer
        }

        MembershipState.EXPIRED -> {
            label = "Истёк"
            container = colors.errorContainer
            content = colors.onErrorContainer
        }

        MembershipState.CANCELLED -> {
            label = "Отменён"
            container = colors.surfaceVariant
            content = colors.onSurfaceVariant
        }

        MembershipState.USED_LIMIT -> {
            label = "Лимит исчерпан"
            container = colors.secondaryContainer
            content = colors.onSecondaryContainer
        }

        null -> {
            label = "Состояние $stateCode"
            container = colors.surfaceVariant
            content = colors.onSurfaceVariant
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = container,
        contentColor = content,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
