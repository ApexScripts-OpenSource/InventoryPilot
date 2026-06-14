import java.sql.SQLException;

public class Main {
    public static void main(String[] args) throws SQLException {

        Database.connect();       // optional safety warm-up
        InitDatabase.initialize(); // ensure tables exist

        new InventoryTableUI();   // launch UI
    }
}

/*
TODO:
* Add ability to delete entire table
 */