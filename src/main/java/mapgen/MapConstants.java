package mapgen;

public class MapConstants {
	public static final int WIDTH = 10;
	public static final int HEIGHT = 5;
	public static final int TOTAL_FIELDS = WIDTH * HEIGHT;
	
	public static final int MIN_GRASS_COUNT = (TOTAL_FIELDS * 48 +  100 - 1) / 100; 
	public static final int MIN_MOUNTAIN_COUNT = (TOTAL_FIELDS * 10 +  100 - 1) / 100; 
	public static final int MIN_WATER_COUNT = (TOTAL_FIELDS * 14 +  100 - 1) / 100; 
	
	public static final int MAX_WATER_ON_ROW = 4;
	public static final int MAX_WATER_ON_COL = 2;
	
	public static final int TOP_ROW = 4;
	public static final int BOTTOM_ROW = 0;
	public static final int LEFT_COL = 0;
	public static final int RIGHT_COL = 9;
	
	public static final int TOTAL_FORT_CANDIDATES = (int)Math.ceil(TOTAL_FIELDS * 0.12);
}
