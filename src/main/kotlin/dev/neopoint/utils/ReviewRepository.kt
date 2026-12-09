package dev.neopoint.utils

import dev.neopoint.model.Review
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.time.LocalDate

object ReviewRepository {

    private val dbFile: File = run {
        val appPath = System.getProperty("jpackage.app-path")
        val baseDir = if (appPath != null) File(appPath).parentFile
        else File(System.getProperty("user.dir"))

        if (baseDir.canWrite()) File(baseDir, "reviews.db")
        else File(System.getProperty("user.home"), ".neopoint/reviews.db")
    }

    private val connection: Connection by lazy {
        dbFile.parentFile.mkdirs()
        DriverManager.getConnection("jdbc:sqlite:${dbFile.absolutePath}").also { conn ->
            conn.createStatement().use {
                it.execute(
                    """
                    CREATE TABLE IF NOT EXISTS reviews (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        full_name TEXT NOT NULL,
                        category TEXT NOT NULL,
                        rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
                        text TEXT NOT NULL,
                        date TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }
    }

    fun add(review: Review) {
        connection.prepareStatement(
            "INSERT INTO reviews (full_name, category, rating, text, date) VALUES (?, ?, ?, ?, ?)"
        ).use { st ->
            st.setString(1, review.fullName)
            st.setString(2, review.category)
            st.setInt(3, review.rating)
            st.setString(4, review.text)
            st.setString(5, review.date.toString())
            st.executeUpdate()
        }
    }

    fun getAll(): List<Review> {
        val result = mutableListOf<Review>()
        connection.createStatement().use { st ->
            st.executeQuery("SELECT full_name, category, rating, text, date FROM reviews ORDER BY id DESC").use { rs ->
                while (rs.next()) {
                    result += Review(
                        fullName = rs.getString("full_name"),
                        category = rs.getString("category"),
                        rating = rs.getInt("rating"),
                        text = rs.getString("text"),
                        date = LocalDate.parse(rs.getString("date"))
                    )
                }
            }
        }
        return result
    }
}