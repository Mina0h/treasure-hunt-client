package mapgen;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import data.Coordinate;
import data.Terrain;
import data.Tile;
import exception.MapValidationFailedException;
import mvc.data.MapValidationObserver;

public class HalfMapValidator_Tests {
	private HalfMap mockedHalfMap = null;
	private MapValidationObserver mockedObserver;
	private HalfMapValidator validator;
	
	@BeforeEach
    void setup() {
        mockedHalfMap = Mockito.mock(HalfMap.class);
        Mockito.when(mockedHalfMap.getWidth()).thenReturn(10);
        Mockito.when(mockedHalfMap.getHeight()).thenReturn(5);
        mockedObserver = Mockito.mock(MapValidationObserver.class);
    }
	
	@Test
	void validate_lessThan24GrassFields_throwsException() {
		Map<Coordinate, Tile> fields = new HashMap<>();
		int grassCount = 0;
		for(int x=0; x< mockedHalfMap.getWidth(); x++) {
			for(int y=0; y<mockedHalfMap.getHeight(); y++) {
				if(grassCount<23) {
					fields.put(new Coordinate(x, y), new Tile(Terrain.GRASS));
					grassCount++;
				} else {
					fields.put(new Coordinate(x, y), new Tile(Terrain.MOUNTAIN));
				}
			}
		}
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertThrows(MapValidationFailedException.class, 
				() -> mapValidator.validate(), 
				"Must throw MapValidationFailedException, if grass-field-count is less than 24!");
		Mockito.verify(mockedObserver, times(1)).onValidationError(anyString());
	}
	
	@Test
	void validate_lessThan5MountainFields_throwsException() {
		Map<Coordinate, Tile> fields = new HashMap<>();
		int mountainCount = 0;
		for(int x=0; x< mockedHalfMap.getWidth(); x++) {
			for(int y=0; y<mockedHalfMap.getHeight(); y++) {
				if(mountainCount<5) {
					fields.put(new Coordinate(x, y), new Tile(Terrain.MOUNTAIN));
					mountainCount++;
				} else {
					fields.put(new Coordinate(x, y), new Tile(Terrain.GRASS));
				}
			}
		}
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertThrows(MapValidationFailedException.class, 
				() -> mapValidator.validate(), 
				"Must throw MapValidationFailedException, if mountain-field-count is less than 5!");
		Mockito.verify(mockedObserver, times(1)).onValidationError(anyString());
	}
	
	@Test
	void validate_lessThan7WaterFields_throwsException() {
		Map<Coordinate, Tile> fields = new HashMap<>();
		int waterCount = 0;
		for(int x=0; x< mockedHalfMap.getWidth(); x++) {
			for(int y=0; y<mockedHalfMap.getHeight(); y++) {
				if(waterCount<7) {
					fields.put(new Coordinate(x, y), new Tile(Terrain.WATER));
					waterCount++;
				} else {
					fields.put(new Coordinate(x, y), new Tile(Terrain.GRASS));
				}
			}
		}
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertThrows(MapValidationFailedException.class, 
				() -> mapValidator.validate(), 
				"Must throw MapValidationFailedException, if water-field-count is less than 7!");
		Mockito.verify(mockedObserver, times(1)).onValidationError(anyString());
	}
	
	@Test
	void validate_noFortCandidate_notifiesObserver_andThrowsException() {

        Map<Coordinate, Tile> fields = new HashMap<>();
		int countFortCandidates = 0;
		for(int x=0; x< mockedHalfMap.getWidth(); x++) {
			for(int y=0; y<mockedHalfMap.getHeight(); y++) {
				Tile tile = new Tile(Terrain.GRASS);
				if(countFortCandidates < 6) {
					tile.setFortCandidate(true);
					countFortCandidates++;
				}
				fields.put(new Coordinate(x,y), tile);
			}
		}
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertThrows(MapValidationFailedException.class, 
				() -> mapValidator.validate(), 
				"Must throw MapValidationFailedException, if fort-candidate-count is less than 6!.");
		Mockito.verify(mockedObserver, times(1)).onValidationError(anyString());
	}
	
	@Test
	void validate_noIsolatedFields_withoutError_passes() {
		int width = 3;
		int height = 3;
		Map<Coordinate, Tile> fields = new HashMap<>();
		for(int x=0; x< width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile = new Tile(Terrain.GRASS);
				fields.put(new Coordinate(x,y), tile);
			}
		}
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertDoesNotThrow(()-> mapValidator.validateNoIsolatedFields());
		Mockito.verify(mockedObserver, never()).onValidationError(anyString());
	}
	
	@Test
	void validate_IsolatedField_notifiesObserver_andThrowsException() {
		int width = 3;
		int height = 3;
		Map<Coordinate, Tile> fields = new HashMap<>();
		for(int x=0; x< width; x++) {
			for(int y=0; y<height; y++) {
				Tile tile;
				if((x==1 && y==1) || (x==0 && y==2)) {
					tile = new Tile(Terrain.GRASS);
				} else {
					tile = new Tile(Terrain.WATER);
				}
				fields.put(new Coordinate(x,y), tile);
			}
		}
		
		Mockito.when(mockedHalfMap.getFields()).thenReturn(fields);
		HalfMapValidator mapValidator = new HalfMapValidator(mockedHalfMap);
		mapValidator.addObserver(mockedObserver);
		
		Assertions.assertThrows(MapValidationFailedException.class, () -> mapValidator.validateNoIsolatedFields());
		Mockito.verify(mockedObserver, times(1)).onValidationError(anyString());
	}
}
