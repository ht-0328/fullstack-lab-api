package com.example.fullstacklab.api.generated.model

import java.util.Objects
import com.fasterxml.jackson.annotation.JsonProperty
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.DecimalMin
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import jakarta.validation.Valid

/**
 * タスク。登録、一覧取得、詳細取得、完了のレスポンスで返す。
 * @param id タスクの ID。登録時に自動で採番する
 * @param title タスクのタイトル
 * @param createdBy 登録者の ID。登録時のヘッダー X-User-Id の値
 * @param createdByName 登録者の名前。登録時のヘッダー X-User-Name の値
 * @param createdAt 登録日時。登録時の時刻を自動で設定する
 * @param description タスクの説明。説明が無ければ null
 * @param dueDate タスクの期限日。期限日が無ければ null
 * @param completedAt 完了日時。null なら未完了
 */
data class Task(

    @param:JsonProperty("id", required = true)
    @get:JsonProperty("id", required = true) val id: kotlin.Long,

    @param:JsonProperty("title", required = true)
    @get:JsonProperty("title", required = true) val title: kotlin.String,

    @param:JsonProperty("createdBy", required = true)
    @get:JsonProperty("createdBy", required = true) val createdBy: kotlin.String,

    @param:JsonProperty("createdByName", required = true)
    @get:JsonProperty("createdByName", required = true) val createdByName: kotlin.String,

    @param:JsonProperty("createdAt", required = true)
    @get:JsonProperty("createdAt", required = true) val createdAt: java.time.OffsetDateTime,

    @param:JsonProperty("description")
    @get:JsonProperty("description") val description: kotlin.String? = null,

    @field:Valid
    @param:JsonProperty("dueDate")
    @get:JsonProperty("dueDate") val dueDate: java.time.LocalDate? = null,

    @param:JsonProperty("completedAt")
    @get:JsonProperty("completedAt") val completedAt: java.time.OffsetDateTime? = null
) {

}

