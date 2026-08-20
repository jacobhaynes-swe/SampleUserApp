# SQLite vs. Room: Data Layer Comparison

This document compares the traditional **SQLite (SQLiteOpenHelper)** approach with **Room Persistence Library**, which is the recommended way to handle databases in Android (and now supports Kotlin Multiplatform).

## Summary Comparison

| Feature | SQLite (Native) | Room |
| :--- | :--- | :--- |
| **Complexity** | High (lots of boilerplate) | Low (annotation-driven) |
| **Type Safety** | Low (uses String queries) | High (compile-time checked SQL) |
| **Migration** | Manual and error-prone | Structured and automated options |
| **Reactive UI** | Manual implementation | First-class support (Flow, LiveData) |
| **Code Size** | Large (helper classes, cursors) | Small (DAOs and Entities) |

---

## 1. Defining the Schema

In SQLite, you usually define your schema as constant strings. In Room, you use Kotlin data classes with annotations.

````carousel
```kotlin
// --- SQLite ---
// Manual schema definition
object UserContract {
    const val TABLE_NAME = "users"
    const val COLUMN_ID = "id"
    const val COLUMN_NAME = "name"

    const val CREATE_TABLE = """
        CREATE TABLE $TABLE_NAME (
            $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_NAME TEXT NOT NULL
        )
    """
}
```
<!-- slide -->
```kotlin
// --- Room ---
// Schema defined by Entity class
@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    @ColumnInfo(name = "name") val name: String
)
```
````

---

## 2. Accessing Data (DAO)

Room handles the conversion between database cursors and your data objects automatically. In pure SQLite, you must write the mapping logic yourself.

````carousel
```kotlin
// --- SQLite DAO ---
fun getUsers(): List<User> {
    val users = mutableListOf<User>()
    val db = dbHelper.readableDatabase
    val cursor = db.rawQuery("SELECT * FROM users", null)

    with(cursor) {
        while (moveToNext()) {
            val id = getInt(getColumnIndexOrThrow("id"))
            val name = getString(getColumnIndexOrThrow("name"))
            users.add(User(id, name))
        }
    }
    cursor.close()
    return users
}
```
<!-- slide -->
```kotlin
// --- Room DAO ---
@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAll(): Flow<List<User>>

    @Insert
    suspend fun insert(user: User)
}
```
````

---

## 3. Database Management

Room abstracts the `SQLiteOpenHelper` and provides a clean interface for database access.

````carousel
```kotlin
// --- SQLite Helper ---
class MyDbHelper(context: Context) : SQLiteOpenHelper(
    context, DATABASE_NAME, null, DATABASE_VERSION
) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(UserContract.CREATE_TABLE)
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        // Handle migrations manually
    }
}
```
<!-- slide -->
```kotlin
// --- Room Database ---
@Database(entities = [User::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
}

// Usage:
// val db = Room.databaseBuilder(context, AppDatabase::class.java, "db").build()
```
````

---

## Recommendation for this Project

Since this is a Kotlin Multiplatform (KMP) project, you have two modern choices:

1.  **Room (KMP)**: Now supports common code, allowing you to share your data layer across Android, iOS, and other platforms.
2.  **SQLDelight**: A popular KMP alternative that generates type-safe Kotlin APIs from your SQL files.

> [!TIP]
> **Use Room** if you want a familiar, annotation-based experience with minimal boilerplate. It is the official Android recommendation and has excellent IDE support.

> [!WARNING]
> **Avoid Native SQLite** unless you have extremely niche performance requirements or are working on a very legacy codebase where adding Room is not feasible. The risk of runtime SQL errors and manual cursor management is significantly higher.
