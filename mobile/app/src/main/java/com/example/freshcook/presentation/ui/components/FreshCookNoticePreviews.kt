package com.example.freshcook.presentation.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.freshcook.presentation.ui.theme.FreshCookTheme

/** Варианты информационного уведомления, макеты 21–23. */
@Composable
private fun NoticeSamples() {
    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Информация", style = MaterialTheme.typography.titleMedium)
            FreshCookNotice("Перед выходом синхронизируйте локальные изменения.")
            Text("Предупреждение", style = MaterialTheme.typography.titleMedium)
            FreshCookNotice("При изменении почты понадобится её подтвердить.", type = FreshCookNoticeType.WARNING)
            Text("Успех", style = MaterialTheme.typography.titleMedium)
            FreshCookNotice("Изменения профиля сохранены.", type = FreshCookNoticeType.SUCCESS)
            Text("Ошибка", style = MaterialTheme.typography.titleMedium)
            FreshCookNotice("Не удалось сохранить изменения.", type = FreshCookNoticeType.ERROR)
        }
    }
}

@Preview(name = "Notice – Light", showBackground = true, widthDp = 390)
@Composable
private fun NoticeLightPreview() {
    FreshCookTheme(darkTheme = false) { NoticeSamples() }
}

@Preview(name = "Notice – Dark", showBackground = true, widthDp = 390)
@Composable
private fun NoticeDarkPreview() {
    FreshCookTheme(darkTheme = true) { NoticeSamples() }
}
