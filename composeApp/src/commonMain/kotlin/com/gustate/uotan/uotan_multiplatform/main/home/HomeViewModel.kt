package com.gustate.uotan.uotan_multiplatform.main.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.gustate.uotan.uotan_multiplatform.main.home.net.HomeRepository

/** 首页只持有两条分页流，页码、重试和并发保护全部交给 Paging 3。 */
class HomeViewModel(
    repository: HomeRepository = HomeRepository(),
) : ViewModel() {
    val latest = repository.latest().flow.cachedIn(scope = viewModelScope)
    val recommended = repository.recommended().flow.cachedIn(scope = viewModelScope)
}
