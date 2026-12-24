package com.bereydev.donogi.ui.common.screens.breed

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bereydev.donogi.common.ResourcesProvider
import com.bereydev.donogi.common.findEnumByNameOrNull
import com.bereydev.donogi.data.domain.model.Breed
import com.bereydev.donogi.data.domain.model.PetType
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_BREED_VALUE
import com.bereydev.donogi.navigation.ROUTE_ARGUMENT_PET_TYPE_VALUE
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SelectBreedViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    resourcesProvider: ResourcesProvider
) : ViewModel() {

    private val _state = MutableStateFlow(SelectBreedState())
    val state: StateFlow<SelectBreedState> = _state.asStateFlow()

    init {
        _state.update {
            it.copy(isLoading = true)
        }
        val petType = savedStateHandle.remove<String?>(ROUTE_ARGUMENT_PET_TYPE_VALUE)?.let { petTypeValue ->
            findEnumByNameOrNull<PetType>(petTypeValue)
        }
        savedStateHandle.remove<String?>(ROUTE_ARGUMENT_BREED_VALUE)?.let { breedValue ->
            when(petType) {
                PetType.Dog -> Breed.supportedDogBreeds
                PetType.Cat -> Breed.supportedCatBreeds
                else -> emptyList()
            }.find { it.value == breedValue }?.let { breed ->
                _state.update {
                    it.copy(selectedBreed = breed)
                }
            }
        }
        viewModelScope.launch {
            val breeds = when (petType) {
                PetType.Dog -> Breed.getSortedSupportedDogBreeds(
                    getBreedName = {
                        resourcesProvider.getString(it)
                    }
                )

                PetType.Cat -> Breed.getSortedSupportedCatBreeds(
                    getBreedName = {
                        resourcesProvider.getString(it)
                    }
                )

                else -> emptyList()
            }
            _state.update {
                it.copy(
                    isLoading = false,
                    initialBreeds = breeds,
                    breeds = breeds
                )
            }
        }
    }

    fun onEvent(event: SelectBreedEvent) {
        when (event) {
            is SelectBreedEvent.OnBreedSelect -> handleBreedClick(event.breed)
            is SelectBreedEvent.OnBreedSearchTextChange -> handleOnBreedSearchTextChange(event.text)
        }
    }

    private fun handleBreedClick(breed: Breed) {
        _state.update {
            it.copy(selectedBreed = breed)
        }
    }

    private fun handleOnBreedSearchTextChange(text: String) {
        if(text.isBlank()) {
            _state.update {
                it.copy(breeds = _state.value.initialBreeds)
            }
        } else {
            _state.update {
                it.copy(breeds = _state.value.initialBreeds.filter { it.value?.contains(text, true)?: false }) // todo: change value to nameResId
            }
        }
    }
}

data class SelectBreedState(
    val isLoading: Boolean = false,
    val selectedBreed: Breed = Breed.noBreed,
    val initialBreeds: List<Breed> = emptyList(),
    val breeds: List<Breed> = emptyList()
)

sealed class SelectBreedEvent {
    data class OnBreedSelect(val breed: Breed) : SelectBreedEvent()
    data class OnBreedSearchTextChange(val text: String) : SelectBreedEvent()
}
