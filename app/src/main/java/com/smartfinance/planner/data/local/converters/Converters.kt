package com.smartfinance.planner.data.local.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smartfinance.planner.data.local.entity.LedgerEntryType
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import com.smartfinance.planner.domain.planner.model.PlanType
import java.lang.reflect.Type

class Converters {
    private val gson = Gson()
    private val itemQtyListType: Type = TypeToken.getParameterized(List::class.java, SelectedItemQty::class.java).type

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(name: String): TransactionType = TransactionType.valueOf(name)

    @TypeConverter
    fun fromLedgerEntryType(type: LedgerEntryType): String = type.name

    @TypeConverter
    fun toLedgerEntryType(name: String): LedgerEntryType = LedgerEntryType.valueOf(name)

    @TypeConverter
    fun fromPriority(p: Priority): String = p.name

    @TypeConverter
    fun toPriority(name: String): Priority = Priority.valueOf(name)

    @TypeConverter
    fun fromNeedWant(n: NeedWant): String = n.name

    @TypeConverter
    fun toNeedWant(name: String): NeedWant = NeedWant.valueOf(name)

    @TypeConverter
    fun fromRequirementStatus(s: RequirementStatus): String = s.name

    @TypeConverter
    fun toRequirementStatus(name: String): RequirementStatus = RequirementStatus.valueOf(name)

    @TypeConverter
    fun fromPlanType(p: PlanType): String = p.name

    @TypeConverter
    fun toPlanType(name: String): PlanType = PlanType.valueOf(name)

    @TypeConverter
    fun fromSelectedItemQtyList(list: List<SelectedItemQty>): String = gson.toJson(list)

    @TypeConverter
    fun toSelectedItemQtyList(json: String): List<SelectedItemQty> =
        gson.fromJson(json, itemQtyListType)
}