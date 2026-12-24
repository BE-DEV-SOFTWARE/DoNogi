package com.bereydev.donogi.ui.profile.myadvertisements

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.bereydev.donogi.BOTTOM_BAR_ROUNDED_EXTRA_PADDING
import com.bereydev.donogi.R
import com.bereydev.donogi.data.domain.model.Mocks
import com.bereydev.donogi.ui.common.components.AdvertisementCard
import com.bereydev.donogi.ui.common.components.DoNogiGlobalStateScreenWrapper
import com.bereydev.donogi.ui.common.components.GradientMaterialButtonV2
import com.bereydev.donogi.ui.common.components.HeaderBlurryComponent
import com.bereydev.donogi.ui.theme.Cowpeas
import com.bereydev.donogi.ui.theme.Dimensions
import com.bereydev.donogi.ui.theme.GrayNo4
import com.bereydev.donogi.ui.theme.Percentage
import com.bereydev.donogi.ui.theme.PoppinsRegular16
import com.bereydev.donogi.ui.theme.PoppinsRegular20
import com.bereydev.donogi.ui.theme.PoppinsSemiBold20
import com.bereydev.donogi.ui.utils.PhonePreviewAppTheme

private val itemsWidthPercent = Percentage.percent_90

@Composable
fun MyAdvertisementsScreen(
    state: MyAdvertisementsState,
    onAdvertisementClick: (advertisementId: String) -> Unit,
    onAddAdClick: () -> Unit,
    onBackButtonClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    onLoginClick: () -> Unit,
) {

    DoNogiGlobalStateScreenWrapper(
        showError = state.isError,
        showAuthError = state.isUserLoggedIn.not() || state.isAuthError,
        backButtonVisible = false,
        showLoading = state.isLoading,
        onCreateAccountClick = onCreateAccountClick,
        onLoginClick = onLoginClick,
        onBackButtonClick = onBackButtonClick
    ) {
        if(!state.isLoading) {
            HeaderBlurryComponent(
                title = stringResource(id = R.string.profile_your_ads),
                onBackArrowClick = onBackButtonClick,
                closeButtonVisible = false,
                bottomButton = {
                    GradientMaterialButtonV2(
                        modifier = Modifier
                            .fillMaxWidth(),
                        elevation = Dimensions.CommonElevation,
                        onClick = {
                            onAddAdClick()
                        }
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.plus_small),
                            contentDescription = null,
                            tint = Color.Unspecified
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(id = R.string.create_a_new_add),
                            style = PoppinsRegular20,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                },
                bottomButtonText = stringResource(id = R.string.add_your_ad),
                onBottomButtonClick = {
                    onAddAdClick()
                }
            ) { innerPadding ->
                if (state.lostPetAdvertisements.isEmpty() && state.foundPetAdvertisements.isEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding() + 20.dp))
                        Text(
                            text = stringResource(id = R.string.no_adds_aded),
                            style = PoppinsRegular16.copy(
                                color = GrayNo4
                            )
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Image(
                            modifier = Modifier.fillMaxWidth(0.6f),
                            painter = painterResource(id = R.drawable.confused_dog),
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding() + 20.dp))
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        item {
                            Spacer(modifier = Modifier.height(innerPadding.calculateTopPadding()))
                        }
                        if (state.lostPetAdvertisements.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                    text = stringResource(id = R.string.i_lost_my_pet),
                                    style = PoppinsSemiBold20.copy(
                                        color = Cowpeas
                                    )
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                            items(state.lostPetAdvertisements) { advertisement ->
                                AdvertisementCard(
                                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                    advertisement = advertisement,
                                    elevation = CardDefaults.cardElevation(21.dp),
                                    onClick = {
                                        onAdvertisementClick(advertisement.id)
                                    },
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                        }
                        if (state.foundPetAdvertisements.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(20.dp))
                                Text(
                                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                    text = stringResource(id = R.string.im_looking_for_the_owner),
                                    style = PoppinsSemiBold20.copy(
                                        color = Cowpeas
                                    )
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                            items(state.foundPetAdvertisements) { advertisement ->
                                AdvertisementCard(
                                    modifier = Modifier.fillMaxWidth(itemsWidthPercent),
                                    advertisement = advertisement,
                                    elevation = CardDefaults.cardElevation(21.dp),
                                    onClick = {
                                        onAdvertisementClick(advertisement.id)
                                    },
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                            }
                            item {
                                Spacer(modifier = Modifier.height(40.dp + BOTTOM_BAR_ROUNDED_EXTRA_PADDING))
                            }
                        }
                        item {
                            Spacer(modifier = Modifier.height(innerPadding.calculateBottomPadding()))
                        }
                    }
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF7DA
)
@Composable
fun MyAdvertisementsScreenPreview() {
    PhonePreviewAppTheme {
        MyAdvertisementsScreen(
            state = MyAdvertisementsState(
                lostPetAdvertisements = listOf(Mocks.advertisement, Mocks.advertisement),
                foundPetAdvertisements = listOf(Mocks.advertisement, Mocks.advertisement)
            ),
            onAdvertisementClick = {},
            onAddAdClick = {},
            onBackButtonClick = {},
            onCreateAccountClick = {},
            onLoginClick = {}
        )
    }
}
