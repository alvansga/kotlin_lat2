package com.polytron.kotlin_lat2.viewmodels

import android.content.Context
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorManager
import androidx.core.content.ContextCompat.getSystemService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.polytron.kotlin_lat2.interfaces.MemoViewModelBehaviors
import com.polytron.kotlin_lat2.models.Memo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MemoViewModel(context: Context) : ViewModel(), MemoViewModelBehaviors {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("memos", Context.MODE_PRIVATE)
    private val _memos = MutableStateFlow( loadMemos() )
    val memos: StateFlow<List<Memo>> = _memos

    override fun loadMemos(): List<Memo> {
        return sharedPreferences.all.mapNotNull {
            (key, value) ->
                if (value is String) Memo(key, value) else null
        }
    }

    override fun addMemo(memo: Memo) {
        viewModelScope.launch {
            _memos.value += memo
            sharedPreferences.edit().putString( memo.title, memo.content ).apply()
        }
    }

    override fun updateMemo(memo: Memo){
        viewModelScope.launch {
            _memos.value = _memos.value.map {
                if(it.title == memo.title) memo else it
            }
            sharedPreferences.edit().putString(memo.title, memo.content).apply()
        }
    }

    override fun deleteMemo(memo: Memo) {
        _memos.value = _memos.value.filter {
            it.title != memo.title
        }
        sharedPreferences.edit().remove(memo.title).apply()
    }
}