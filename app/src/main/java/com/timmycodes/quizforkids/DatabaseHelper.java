package com.timmycodes.quizforkids;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    //constant DB variables
    public static final String DATABASE_NAME = "QUIZ.DB";

    //REGISTERED USER TABLE
    public static final String USER_TABLE_NAME = "users";
    public static final String USER_COL_1 = "EMAIL"; //used as primary key
    public static final String USER_COL_2 = "USERNAME";
    public static final String USER_COL_3 = "PASSWORD";

    //USER RESULTS TABLE -> track attempts and points
    public static final String RESULTS_TABLE_NAME = "results";
    public static final String RESULTS_COL_1 = "EMAIL"; //used to relate results to user
    public static final String RESULTS_COL_2 = "CATEGORY";
    public static final String RESULTS_COL_3 = "START_TIME"; //primary key for each result record
    public static final String RESULTS_COL_4 = "POINTS";

    //ANIMALS QUIZ TABLE -> holds question number (ID), questions, images, and solutions
    public static final String ANIMALS_TABLE_NAME = "animals";
    public static final String ANIMALS_COL_1 = "ID";
    public static final String ANIMALS_COL_2 = "QUESTION";
    public static final String ANIMALS_COL_3 = "IMAGE";
    public static final String ANIMALS_COL_4 = "SOLUTION";

    //CARTOONS QUIZ TABLE -> holds question number (ID), questions, options x 3, and solutions
    public static final String CARTOONS_TABLE_NAME = "cartoons";
    public static final String CARTOONS_COL_1 = "ID";
    public static final String CARTOONS_COL_2 = "QUESTION";
    public static final String CARTOONS_COL_3 = "IMAGE";
    public static final String CARTOONS_COL_4 = "OPTION_1";
    public static final String CARTOONS_COL_5 = "OPTION_2";
    public static final String CARTOONS_COL_6 = "OPTION_3";
    public static final String CARTOONS_COL_7 = "SOLUTION";

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, 4);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        //create USER_TABLE
        db.execSQL("CREATE TABLE " + USER_TABLE_NAME + " (" +
                USER_COL_1 + " TEXT PRIMARY KEY, " +
                USER_COL_2 + " TEXT, " +
                USER_COL_3 + " TEXT)");

        //create RESULTS_TABLE
        db.execSQL("CREATE TABLE " + RESULTS_TABLE_NAME + " (" +
                RESULTS_COL_1 + " TEXT, " +
                RESULTS_COL_2 + " TEXT, " +
                RESULTS_COL_3 + " TEXT PRIMARY KEY, " +
                RESULTS_COL_4 + " INTEGER)");

        //create ANIMALS_TABLE
        db.execSQL("CREATE TABLE " + ANIMALS_TABLE_NAME + " (" +
                ANIMALS_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                ANIMALS_COL_2 + " TEXT, " +
                ANIMALS_COL_3 + " INTEGER, " +
                ANIMALS_COL_4 + " TEXT)");

        //create CARTOONS_TABLE
        db.execSQL("CREATE TABLE " + CARTOONS_TABLE_NAME + " (" +
                CARTOONS_COL_1 + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                CARTOONS_COL_2 + " TEXT, " +
                CARTOONS_COL_3 + " INTEGER, " +
                CARTOONS_COL_4 + " TEXT, " +
                CARTOONS_COL_5 + " TEXT, " +
                CARTOONS_COL_6 + " TEXT, " +
                CARTOONS_COL_7 + " TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + USER_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + RESULTS_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + ANIMALS_TABLE_NAME);
        db.execSQL("DROP TABLE IF EXISTS " + CARTOONS_TABLE_NAME);

        onCreate(db);
    }

    //-------------------------USER TABLE FUNCTIONS-------------------------

    //add user to user table in database
    public Boolean insertUser(String username, String email, String password)
    {
        //get reference to database
        SQLiteDatabase db = this.getWritableDatabase();
        //store values for processing by resolver
        ContentValues contentValues = new ContentValues();
        contentValues.put(USER_COL_1, email);
        contentValues.put(USER_COL_2, username);
        contentValues.put(USER_COL_3, password);

        //insert values into db table
        long result = db.insert(USER_TABLE_NAME, null, contentValues);

        return result != -1;
    }

    //check if user already exists in database
    public Boolean userExists(String email, String userName)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + USER_TABLE_NAME + " WHERE " + USER_COL_1 + " = ? OR " + USER_COL_2 + " = ?", new String[]{email, userName});

        Boolean result = cursor.getCount() > 0;
        cursor.close();

        return result; //returns true if user already exists
    }

    //check the username and password login details
    public Boolean validateLogin(String username, String password)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM users WHERE USERNAME = ? AND PASSWORD = ?", new String[]{username, password});

        Boolean result = cursor.getCount() > 0;
        cursor.close();

        return result;
    }
    public Cursor viewAllRecords()
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor res = db.rawQuery("SELECT * FROM " + USER_TABLE_NAME, null);

        return res;
    }

    //get user record
    public Cursor getUser(String userName)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + USER_TABLE_NAME + " WHERE " + USER_COL_2 + " = ?", new String[]{userName});
        cursor.moveToFirst();

        return cursor;
    }

    public Boolean changeUserPassword(String username, String password)
    {
        SQLiteDatabase db = this.getWritableDatabase();

        //db.execSQL("UPDATE " + USER_TABLE_NAME + " SET " +  USER_COL_3 + " = ? WHERE " + USER_COL_2 + " = ?", new String[] {password, username});

        ContentValues contentValues = new ContentValues();
        contentValues.put(USER_COL_3, password);

        long result = db.update(USER_TABLE_NAME, contentValues, USER_COL_2 + " = ?", new String[]{username});

        return result != -1;
    }


    //-------------------------RESULTS TABLE FUNCTIONS-------------------------

    //add quiz result details to results table in database
    public Boolean insertResult(String email, String category, String startTime, Integer points)
    {
        //get db writable instance
        SQLiteDatabase db = this.getWritableDatabase();

        //create content values object to add values to DB
        ContentValues contentValues = new ContentValues();
        contentValues.put(RESULTS_COL_1, email);
        contentValues.put(RESULTS_COL_2, category);
        contentValues.put(RESULTS_COL_3, startTime);
        contentValues.put(RESULTS_COL_4, points);

        //insert values into DB table
        long result = db.insert(RESULTS_TABLE_NAME, null, contentValues);

        return result != -1;
    }

    public Cursor getResults(String email)
    {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + RESULTS_TABLE_NAME + " WHERE " + RESULTS_COL_1 + " = ?", new String[]{email});

        return cursor;
    }

    public Cursor getResultsTimeDesc(String email)
    {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + RESULTS_TABLE_NAME +
                " WHERE " + RESULTS_COL_1 + " = ?" +
                " ORDER BY " + RESULTS_COL_3 + " DESC", new String[]{email});

        return cursor;
    }

    public Cursor getResultsCatAnimals(String email)
    {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + RESULTS_TABLE_NAME +
                " WHERE " + RESULTS_COL_1 + " = ?" +
                " ORDER BY " + RESULTS_COL_2 + " ASC", new String[]{email});

        return cursor;
    }
    public Cursor getResultsCatCartoons(String email)
    {
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + RESULTS_TABLE_NAME +
                " WHERE " + RESULTS_COL_1 + " = ?" +
                " ORDER BY " + RESULTS_COL_2 + " ASC", new String[]{email});

        return cursor;
    }


    //get total overall points tally for a user (default is time ascending)
    public int getTotalPoints(String email)
    {
        int total = 0;

        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + DatabaseHelper.RESULTS_COL_4 + ") as TOTAL FROM " + DatabaseHelper.RESULTS_TABLE_NAME + " WHERE " + DatabaseHelper.RESULTS_COL_1 + " = ?", new String[]{email});

        if(cursor.moveToFirst())
        {
            total = cursor.getInt(cursor.getColumnIndexOrThrow("TOTAL"));
            cursor.close();
        }

        return total;
    }

    //-------------------------ANIMALS TABLE FUNCTIONS-------------------------

    //inserts questions in DB from object array
    public Boolean insertAnimalData(Question question)
    {
        //get reference to database
        SQLiteDatabase db = this.getWritableDatabase();
        //store values for processing by resolver
        ContentValues contentValues = new ContentValues();
        contentValues.put(ANIMALS_COL_2, question.getQuestion());
        contentValues.put(ANIMALS_COL_3, question.getImageRes());
        contentValues.put(ANIMALS_COL_4, question.getSolution());

        //insert values into db table
        long result = db.insert(ANIMALS_TABLE_NAME, null, contentValues);


        return result != -1;
    }

    //returns true if questions already loaded in DB
    public boolean animalQsExist() {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + ANIMALS_TABLE_NAME, null);

        Boolean result = cursor.getCount() > 0;
        cursor.close();


        return result; //returns true if questions already loaded
    }

    //returns cursor to the set of 4 randomly generated questions
    public Cursor getAnimalQuestionSet(String [] qNumArray)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + ANIMALS_TABLE_NAME +
                " WHERE " + ANIMALS_COL_1 + " = ? OR " +
                            ANIMALS_COL_1 + " = ? OR " +
                            ANIMALS_COL_1 + " = ? OR " +
                            ANIMALS_COL_1 + " = ?", qNumArray);
        cursor.moveToFirst();

        return cursor;
    }

    //-------------------------CARTOONS TABLE FUNCTIONS-------------------------
    //returns true if questions already loaded in DB
    public boolean cartoonQsExist() {

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + CARTOONS_TABLE_NAME, null);

        Boolean result = cursor.getCount() > 0;
        cursor.close();

        return result; //returns true if questions already loaded
    }
    //inserts questions in DB from object array
    public Boolean insertCartoonData(Question question)
    {
        //get reference to database
        SQLiteDatabase db = this.getWritableDatabase();

        //store values for processing by resolver
        ContentValues contentValues = new ContentValues();
        contentValues.put(CARTOONS_COL_2, question.getQuestion());
        contentValues.put(CARTOONS_COL_3, question.getImageRes());
        contentValues.put(CARTOONS_COL_4, question.getOption1());
        contentValues.put(CARTOONS_COL_5, question.getOption2());
        contentValues.put(CARTOONS_COL_6, question.getOption3());
        contentValues.put(CARTOONS_COL_7, question.getSolution());

        //insert values into db table
        long result = db.insert(CARTOONS_TABLE_NAME, null, contentValues);

        return result != -1;
    }

    //returns cursor to the set of 4 randomly generated questions
    public Cursor getCartoonQuestionSet(String [] qNumArray)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + CARTOONS_TABLE_NAME +
                " WHERE " + CARTOONS_COL_1 + " = ? OR " +
                CARTOONS_COL_1 + " = ? OR " +
                CARTOONS_COL_1 + " = ? OR " +
                CARTOONS_COL_1 + " = ?", qNumArray);
        cursor.moveToFirst();

        return cursor;
    }


}
