package com.example.smartbudget.data.repository

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.smartbudget.data.model.Category
import com.example.smartbudget.data.model.CategoryPresets
import com.example.smartbudget.data.model.Expense
import com.example.smartbudget.data.model.PaymentMethod
import java.util.Date

internal class SmartBudgetDbHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                icon TEXT NOT NULL,
                color INTEGER NOT NULL,
                is_active INTEGER NOT NULL DEFAULT 1
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount REAL NOT NULL,
                currency TEXT NOT NULL,
                date_ms INTEGER NOT NULL,
                category_id INTEGER NOT NULL,
                note TEXT NOT NULL,
                payment_method TEXT NOT NULL,
                created_at_ms INTEGER NOT NULL,
                updated_at_ms INTEGER NOT NULL,
                FOREIGN KEY(category_id) REFERENCES categories(id) ON DELETE CASCADE
            )
            """.trimIndent()
        )

        seedCategories(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS expenses")
        db.execSQL("DROP TABLE IF EXISTS categories")
        onCreate(db)
    }

    private fun seedCategories(db: SQLiteDatabase) {
        CategoryPresets.ALL.forEach { category ->
            db.insert("categories", null, ContentValues().apply {
                put("id", category.id)
                put("name", category.name)
                put("icon", category.icon)
                put("color", category.color.value.toLong().toInt())
                put("is_active", if (category.isActive) 1 else 0)
            })
        }
    }

    fun loadAllCategories(): List<Category> {
        val result = mutableListOf<Category>()
        readableDatabase.query(
            "categories",
            arrayOf("id", "name", "icon", "is_active"),
            null,
            null,
            null,
            null,
            "id ASC"
        ).use { c ->
            while (c.moveToNext()) {
                val id = c.getLong(0)
                val preset = CategoryPresets.ALL.find { it.id == id }
                val color = preset?.color ?: CategoryPresets.OTHER.color
                result.add(
                    Category(
                        id = id,
                        name = c.getString(1),
                        icon = c.getString(2),
                        color = color,
                        isActive = c.getInt(3) == 1
                    )
                )
            }
        }
        return result
    }

    fun loadAllExpenses(): List<Expense> {
        val result = mutableListOf<Expense>()
        readableDatabase.query(
            "expenses",
            arrayOf("id", "amount", "currency", "date_ms", "category_id", "note", "payment_method", "created_at_ms", "updated_at_ms"),
            null,
            null,
            null,
            null,
            "date_ms DESC"
        ).use { c ->
            while (c.moveToNext()) {
                result.add(
                    Expense(
                        id = c.getLong(0),
                        amount = c.getDouble(1),
                        currency = c.getString(2),
                        date = Date(c.getLong(3)),
                        categoryId = c.getLong(4),
                        note = c.getString(5),
                        paymentMethod = PaymentMethod.valueOf(c.getString(6)),
                        createdAt = Date(c.getLong(7)),
                        updatedAt = Date(c.getLong(8))
                    )
                )
            }
        }
        return result
    }

    fun insertCategory(name: String, icon: String): Long {
        return writableDatabase.insert("categories", null, ContentValues().apply {
            put("name", name)
            put("icon", icon)
            put("color", CategoryPresets.OTHER.color.value.toLong().toInt())
            put("is_active", 1)
        })
    }

    fun updateCategoryActive(categoryId: Long, isActive: Boolean): Int {
        return writableDatabase.update(
            "categories",
            ContentValues().apply { put("is_active", if (isActive) 1 else 0) },
            "id = ?",
            arrayOf(categoryId.toString())
        )
    }

    fun deleteCategory(categoryId: Long): Int {
        writableDatabase.delete("expenses", "category_id = ?", arrayOf(categoryId.toString()))
        return writableDatabase.delete("categories", "id = ?", arrayOf(categoryId.toString()))
    }

    fun insertExpense(expense: Expense): Long {
        return writableDatabase.insert("expenses", null, ContentValues().apply {
            put("amount", expense.amount)
            put("currency", expense.currency)
            put("date_ms", expense.date.time)
            put("category_id", expense.categoryId)
            put("note", expense.note)
            put("payment_method", expense.paymentMethod.name)
            put("created_at_ms", expense.createdAt.time)
            put("updated_at_ms", expense.updatedAt.time)
        })
    }

    fun updateExpense(expense: Expense): Int {
        return writableDatabase.update(
            "expenses",
            ContentValues().apply {
                put("amount", expense.amount)
                put("currency", expense.currency)
                put("date_ms", expense.date.time)
                put("category_id", expense.categoryId)
                put("note", expense.note)
                put("payment_method", expense.paymentMethod.name)
                put("updated_at_ms", expense.updatedAt.time)
            },
            "id = ?",
            arrayOf(expense.id.toString())
        )
    }

    fun deleteExpense(expenseId: Long): Int {
        return writableDatabase.delete("expenses", "id = ?", arrayOf(expenseId.toString()))
    }

    /**
     * Exporte toutes les dépenses au format CSV
     */
    fun exportExpensesToCsv(): String {
        val sb = StringBuilder()
        sb.appendLine("id,amount,currency,date,category_id,note,payment_method,created_at,updated_at")
        
        readableDatabase.query("expenses", null, null, null, null, null, "date_ms DESC").use { c ->
            while (c.moveToNext()) {
                val row = listOf(
                    c.getLong(0).toString(),
                    c.getDouble(1).toString(),
                    c.getString(2),
                    Date(c.getLong(3)).toString(),
                    c.getLong(4).toString(),
                    c.getString(5).replace(",", ";"),
                    c.getString(6),
                    Date(c.getLong(7)).toString(),
                    Date(c.getLong(8)).toString()
                ).joinToString(",")
                sb.appendLine(row)
            }
        }
        return sb.toString()
    }

    /**
     * Importe des dépenses depuis un CSV
     * Retourne le nombre d'entrées importées
     */
    fun importExpensesFromCsv(csvContent: String): Int {
        val lines = csvContent.lines().filter { it.isNotBlank() }
        if (lines.size < 2) return 0
        
        var imported = 0
        lines.drop(1).forEach { line ->
            try {
                val parts = line.split(",")
                if (parts.size >= 7) {
                    writableDatabase.insert("expenses", null, ContentValues().apply {
                        put("amount", parts[1].toDoubleOrNull() ?: 0.0)
                        put("currency", parts[2].trim())
                        put("date_ms", System.currentTimeMillis())
                        put("category_id", parts[4].toLongOrNull() ?: 1L)
                        put("note", parts.getOrNull(5)?.replace(";", ",") ?: "")
                        put("payment_method", parts.getOrNull(6)?.trim() ?: "CASH")
                        put("created_at_ms", System.currentTimeMillis())
                        put("updated_at_ms", System.currentTimeMillis())
                    })
                    imported++
                }
            } catch (e: Exception) {
                // Skip invalid lines
            }
        }
        return imported
    }

    companion object {
        private const val DB_NAME = "smartbudget.db"
        private const val DB_VERSION = 1
    }
}
