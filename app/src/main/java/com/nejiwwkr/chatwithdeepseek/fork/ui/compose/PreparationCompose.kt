package com.nejiwwkr.chatwithdeepseek.fork.ui.compose

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nejiwwkr.chatwithdeepseek.fork.R

@Composable
fun TwoColumnCheckboxList(
    items: List<String>,
    modifier: Modifier = Modifier
) {
    // 使用MutableState来跟踪每个复选框的状态
    val checkedStates = remember(items) {
        items.map { mutableStateOf(false) }.toList()
    }

    val midIndex = (items.size + 1) / 2
    val firstColumnItems = items.take(midIndex)
    val secondColumnItems = items.drop(midIndex)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        // 第一列
        Column(modifier = Modifier.weight(1f)) {
            firstColumnItems.forEachIndexed { index, item ->
                CheckboxRow(
                    item = item,
                    checked = checkedStates[index].value,
                    onCheckedChange = { checkedStates[index].value = it }
                )
            }
        }

        // 第二列
        Column(modifier = Modifier.weight(1f)) {
            secondColumnItems.forEachIndexed { index, item ->
                val actualIndex = midIndex + index
                CheckboxRow(
                    item = item,
                    checked = checkedStates[actualIndex].value,
                    onCheckedChange = { checkedStates[actualIndex].value = it },
                )
            }
        }
    }
}

@Composable
fun CheckboxRow(
    item: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min) // 使用最小固有高度
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(
                checkedColor = colorResource(id = R.color.primary_green)
            ),
            modifier = Modifier
                .size(24.dp) // 更小的复选框
                .padding(8.dp) // 移除默认内边距
        )
        Text(
            text = item,
            fontSize = 14.sp, // 稍微小一点的字体
            color = colorResource(R.color.text_primary),
            modifier = Modifier.padding(start = 4.dp)
        )
    }
}

@Composable
fun StringList(items: List<String>) {
    Column(
        modifier = Modifier.verticalScroll(rememberScrollState())
    )  {
        (if (items.size > 3) items.take(3) + "..." else items).forEach { item ->
            Text(
                text = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                fontSize = 14.sp,
                color = colorResource(R.color.text_primary),
                maxLines = 1,        // 限制最大行数为1
                overflow = TextOverflow.Ellipsis  // 超出显示省略号
            )
        }
    }
}