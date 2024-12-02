package com.polytron.kotlin_lat2.interfaces

import com.polytron.kotlin_lat2.models.Memo

interface MemoViewModelBehaviors {
    fun loadMemos(): List<Memo>
    fun addMemo(memo: Memo)
    fun updateMemo(memo: Memo)
    fun deleteMemo(memo: Memo)
}