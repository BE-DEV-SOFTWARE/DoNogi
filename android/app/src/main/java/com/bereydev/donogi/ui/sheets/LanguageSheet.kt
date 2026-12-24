package com.bereydev.donogi.ui.sheets

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.common.components.CircleImage
import com.bereydev.donogi.ui.profile.LanguageUiModel
import com.bereydev.donogi.ui.theme.CrushedAlmond
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.IconDimens
import com.bereydev.donogi.ui.theme.PoppinsBold28
import com.bereydev.donogi.ui.theme.PoppinsRegular20

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageBottomSheet(
    modifier: Modifier = Modifier,
    languages: List<LanguageUiModel>,
    sheetState: SheetState,
    onDismissRequest: () -> Unit,
    currentLanguage: LanguageUiModel? = null,
    onLanguageSelected: (LanguageUiModel) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Color.White,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 40.dp, topEnd = 40.dp)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            item {
                Text(
                    text = stringResource(id = R.string.change_language),
                    style = PoppinsBold28,
                    color = GrayNo4
                )
                Spacer(modifier = Modifier.height(24.dp))
            }
            itemsIndexed(languages) { index, language ->
                LanguageButton(
                    language = language.languageName,
                    flag = language.flagRes,
                    isSelected = language == currentLanguage,
                    onClick = {
                        onLanguageSelected.invoke(language)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = if (index != languages.size - 1) 16.dp else 0.dp)
                )
            }
            item {
                Spacer(modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(24.dp))
            }
        }
    }
}

// fixme can this be common?
@Composable
fun LanguageButton(
    language: String,
    @DrawableRes flag: Int,
    onClick: () -> Unit,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
    buttonColor: Color = if (isSelected) CrushedAlmond else Color.White
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .shadow(
                elevation = 21.dp,
                spotColor = Color(0xFFA19A97),
                ambientColor = Color(0xFFA19A97),
                shape = RoundedCornerShape(20.dp)
            ),
        contentPadding = PaddingValues(vertical = 20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor,
            contentColor = Color.Black
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally)
        ) {
            CircleImage(
                drawableRes = flag,
                contentDescription = "flag",
                modifier = Modifier
                    .size(IconDimens.l_size)
            )
            Text(
                text = language,
                style = PoppinsRegular20,
                color = GrayNo4
            )
        }
    }
}
