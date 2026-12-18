package com.smartfinance.planner.data.local.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smartfinance.planner.data.local.entity.*
import java.lang.reflect.Type

class Converters {
    private val gson = Gson()
    private val itemQtyListType: Type = object : TypeToken<List<SelectedItemQty>>() {}.type

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name

    @TypeConverter
    fun toTransactionType(name: String): TransactionType = TransactionType.valueOf(name)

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
    fun fromTimestamp(ts: Long): Long = ts

    @TypeConverter
    fun toTimestamp(ts: Long): Long = ts

    @TypeConverter
    fun fromSelectedItemQtyList(list: List<SelectedItemQty>): String = gson.toJson(list)

    @TypeConverter
    fun toSelectedItemQtyList(json: String): List<SelectedItemQty> =
        gson.fromJson(json, itemQtyListType)

    data class SelectedItemQty(
        val requirementId: Long,
        val plannedQuantity: Int
    )
}