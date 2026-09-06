package com.gustate.uotan.uotan_multiplatform.content

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.gustate.uotan.uotan_multiplatform.content.model.ResourceCategory
import com.gustate.uotan.uotan_multiplatform.content.net.ResourceRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest

/** 资源页的独立状态，不改变受保护的首页或导航 ViewModel。 */
@OptIn(ExperimentalCoroutinesApi::class)
class ResourceViewModel(repository: ResourceRepository = ResourceRepository()) : ViewModel() {
    private val _category = MutableStateFlow<ResourceCategory?>(value = null)
    val category = _category.asStateFlow()
    val recommended = repository.resources(sort = "recommend").flow.cachedIn(scope = viewModelScope)
    val categories = repository.categories().flow.cachedIn(scope = viewModelScope)
    val resources = category.flatMapLatest { selected ->
        repository.resources(sort = "latest", categoryId = selected?.categoryId).flow
    }.cachedIn(scope = viewModelScope)

    /** 筛选变化取消旧流，交由新的 Pager 刷新；不复用上一个分类的页码。 */
    fun selectCategory(category: ResourceCategory?) {
        _category.value = category
    }
}
