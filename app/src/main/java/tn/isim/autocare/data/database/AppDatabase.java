package tn.isim.autocare.data.database;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import tn.isim.autocare.data.dao.AutoCareDao;
import tn.isim.autocare.data.entity.Intervention;
import tn.isim.autocare.data.entity.Vehicle;


@Database(entities = {Vehicle.class, Intervention.class}, version = 2, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
    private static volatile AppDatabase instance;


    private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE vehicles ADD COLUMN ownerEmail TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE interventions ADD COLUMN garageName TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE interventions ADD COLUMN garagePhone TEXT NOT NULL DEFAULT ''");
            db.execSQL("ALTER TABLE interventions ADD COLUMN result INTEGER NOT NULL DEFAULT 0");
        }
    };

    public abstract AutoCareDao dao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "autocare.db")
                            .addMigrations(MIGRATION_1_2)
                            .build();
                }
            }
        }
        return instance;
    }
}
