import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.io.IOException; 

/**
	Database of available monster types (singleton pattern).

	@author Daniel R. Collins (dcollins@superdan.net)
	@since 2014-07-18
*/

public class MonsterDatabase implements Iterable<Monster> {

 	//--------------------------------------------------------------------------
	//  Constants
	//--------------------------------------------------------------------------

	/** Default file with monster information. */
	private static final String MONSTER_FILE_DEFAULT = "MonsterDatabase.csv";

	//--------------------------------------------------------------------------
	//  Fields
	//--------------------------------------------------------------------------

	/** Name of file with monster information. */
	private static String monsterFile = MONSTER_FILE_DEFAULT;

	/** The singleton class instance. */
	private static MonsterDatabase instance = null;
	
	/** List of Monster records. */
	private List<Monster> monsterList;
	
	/** Maximum length of any monster name. */
	private int maxNameLength;

	//--------------------------------------------------------------------------
	//  Constructors
	//--------------------------------------------------------------------------

	/**
		Constructor (read from dedicated file).
		@throws IOException if file open/read fails
	*/
	protected MonsterDatabase() throws IOException {
		String[][] table = CSVReader.readFile(monsterFile);
		monsterList = new ArrayList<Monster>(table.length - 1);
		for (int i = 1; i < table.length; i++) {
			monsterList.add(new Monster(table[i]));
		}
		setMaxNameLength();
	}

	//--------------------------------------------------------------------------
	//  Methods
	//--------------------------------------------------------------------------

	/**
		Access the singleton class instance.
	*/
	public static MonsterDatabase getInstance() {
		if (instance == null) {
			try {
				instance = new MonsterDatabase();
			}
			catch (IOException e) {
				System.err.println("Failed to read monster database file.");
			}
		}
		return instance;
	}

	/**
	*	Implement the iterable interface.
	*/
	public Iterator<Monster> iterator() {        
		return monsterList.iterator();
	}

	/**
		Get a monster by matching its race.
	*/
	public Monster getByRace(String race) {
		for (Monster m: monsterList) {
			if (m.getRace().equalsIgnoreCase(race)) {
				return m;
			}
		}
		System.err.println("Failed to find monster in database: " + race);
		return null;
	}

	/**
		Get a random monster from the database.
	*/
	public Monster getRandom() {
		int index = Dice.roll(monsterList.size()) - 1;
		return monsterList.get(index);
	}

	/**
		Set an alternate monster database filename.
	*/
	public static void setDatabaseFilename(String filename) {
		monsterFile = filename;	
	}

	/**
		Set the maximum monster name length.
	*/
	private void setMaxNameLength() {
		maxNameLength = 0;
		for (Monster m: monsterList) {
			int length = m.getRace().length();
			if (maxNameLength < length) {
				maxNameLength = length;
			}
		}
	}

	/**
		Get the maximum monster name length.
	*/
	public int getMaxNameLength() {
		return maxNameLength;	
	}

	/**
		Main test method.

		Prints stat blocks for all monsters in database.
		Takes alternate database file from command line.
	*/
	public static void main(String[] args) {
		Dice.initialize();
		if (args.length > 0) {
			setDatabaseFilename(args[0]);
		}
		MonsterDatabase db = getInstance();
		for (Monster m: db) {
			System.out.println(m);
		}
		System.out.println();
	}
}
