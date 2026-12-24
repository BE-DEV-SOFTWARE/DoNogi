
package com.bereydev.donogi.ui.add.pages.photos

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickMultipleVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells.Fixed
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bereydev.donogi.R
import com.bereydev.donogi.ui.add.MAX_PHOTOS_NO
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.PoppinsRegular18

@Composable
fun PhotosPage(
    pictures: List<Uri>,
    onPictureDeleteClick: (Uri) -> Unit,
    onAddPictures: (pictures: List<Uri>) -> Unit
) {
    val multiplePhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = PickMultipleVisualMedia(5),
        onResult = {
            onAddPictures(it)
        }
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = stringResource(R.string.add_pictures_page_info, MAX_PHOTOS_NO),
            style = PoppinsRegular18.copy(color = GrayNo4, textAlign = TextAlign.Start)
        )
        LazyVerticalGrid(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 15.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            columns = Fixed(3),
            content = {
                items(pictures) {
                    ImageTile(
                        uri = it,
                        onDeleteClick = {
                            onPictureDeleteClick(it)
                        }
                    )
                }
                if(pictures.size < MAX_PHOTOS_NO) {
                    item {
                        AddImageTile {
                            multiplePhotoPickerLauncher.launch(
                                PickVisualMediaRequest(ImageOnly)
                            )
                        }
                    }
                }
            }
        )
    }
}

@Composable
fun ImageTile(
    uri: Uri,
    onDeleteClick: () -> Unit
) {
    Box(modifier = Modifier.aspectRatio(1f)) {
        Box(
            modifier = Modifier
                .padding(top = 10.dp, start = 5.dp, end = 5.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(25))
        ) {
            AsyncImage(
                model = uri,
                contentDescription = "Disposable image",
                modifier = Modifier.fillMaxWidth(),
                contentScale = ContentScale.Crop
            )
        }
        Button(
            modifier = Modifier
                .size(28.dp)
                .align(Alignment.TopStart),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White
            ),
            contentPadding = PaddingValues(0.dp),
            elevation = ButtonDefaults.buttonElevation(Dimensions.SmallCommonElevation),
            onClick = onDeleteClick
        ) {
            Icon(
                modifier = Modifier.size(10.dp),
                painter = painterResource(id = R.drawable.close),
                contentDescription = null,
                tint = Color.Unspecified
            )
        }
    }
}

@Composable
fun AddImageTile(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .padding(top = 10.dp, start = 5.dp, end = 5.dp)
            .size(110.dp)
            .aspectRatio(1f)
            .shadow(elevation = Dimensions.CommonElevation, shape = RoundedCornerShape(25.dp))
            .background(color = Color.White, shape = RoundedCornerShape(25.dp))
            .clip(shape = RoundedCornerShape(25.dp))
            .clickable { onClick() }
    ) {
        Icon(
            modifier = Modifier
                .align(Alignment.Center),
            painter = painterResource(id = R.drawable.camera),
            contentDescription = "Camera icon",
            tint = Color.Unspecified
        )
    }
}
