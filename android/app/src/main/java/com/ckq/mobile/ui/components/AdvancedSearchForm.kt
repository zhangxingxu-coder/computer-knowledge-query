package com.ckq.mobile.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.ckq.mobile.model.DomainDTO

/**
 * 高级检索表单（AND-T-024）
 * 领域/课程/著作/类型组合筛选（FR-04.4）。
 */
@Composable
fun AdvancedSearchForm(
    domains: List<DomainDTO>,
    onSearch: (
        domainId: String?,
        courseId: String?,
        bookId: String?,
        type: String?,
        keyword: String?
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    var keyword by remember { mutableStateOf("") }
    var selectedDomainId by remember { mutableStateOf<String?>(null) }
    var courseId by remember { mutableStateOf("") }
    var bookId by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf<String?>(null) }

    androidx.compose.foundation.layout.Column(
        modifier = modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "高级检索",
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedTextField(
            value = keyword,
            onValueChange = { keyword = it },
            label = { Text(text = "关键词") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search)
        )
        OutlinedTextField(
            value = courseId,
            onValueChange = { courseId = it },
            label = { Text(text = "课程标识（可选）") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = bookId,
            onValueChange = { bookId = it },
            label = { Text(text = "著作标识（可选）") },
            modifier = Modifier.fillMaxWidth()
        )
        TypeFilter(
            selectedType = selectedType,
            onTypeSelected = { selectedType = it },
            modifier = Modifier.fillMaxWidth()
        )
        // 领域选择
        DomainSelector(
            domains = domains,
            selectedDomainId = selectedDomainId,
            onDomainSelected = { selectedDomainId = it }
        )
        androidx.compose.material3.Button(
            onClick = {
                onSearch(
                    selectedDomainId,
                    courseId.takeIf { it.isNotEmpty() },
                    bookId.takeIf { it.isNotEmpty() },
                    selectedType,
                    keyword.takeIf { it.isNotEmpty() }
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "检索")
        }
    }
}

@Composable
private fun DomainSelector(
    domains: List<DomainDTO>,
    selectedDomainId: String?,
    onDomainSelected: (String?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    androidx.compose.material3.OutlinedDropDownMenu(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        selectedDomainId = selectedDomainId,
        domains = domains,
        onDomainSelected = { onDomainSelected(it); expanded = false }
    )
}

@Composable
private fun OutlinedDropDownMenu(
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    selectedDomainId: String?,
    domains: List<DomainDTO>,
    onDomainSelected: (String?) -> Unit
) {
    val selectedName = domains.find { it.领域标识 == selectedDomainId }?.领域名称 ?: "全部领域"
    androidx.compose.material3.OutlinedTextField(
        value = selectedName,
        onValueChange = {},
        label = { Text(text = "领域（可选）") },
        modifier = Modifier.fillMaxWidth(),
        readOnly = true,
        trailingIcon = {
            androidx.compose.material3.IconButton(onClick = { onExpandedChange(!expanded) }) {
                androidx.compose.material3.Icon(
                    imageVector = androidx.compose.material.icons.Icons.Default.ArrowDropDown,
                    contentDescription = "选择领域"
                )
            }
        }
    )
    androidx.compose.material3.DropdownMenu(
        expanded = expanded,
        onDismissRequest = { onExpandedChange(false) }
    ) {
        androidx.compose.material3.DropdownMenuItem(
            text = { Text(text = "全部领域") },
            onClick = { onDomainSelected(null) }
        )
        domains.forEach { domain ->
            androidx.compose.material3.DropdownMenuItem(
                text = { Text(text = domain.领域名称) },
                onClick = { onDomainSelected(domain.领域标识) }
            )
        }
    }
}
